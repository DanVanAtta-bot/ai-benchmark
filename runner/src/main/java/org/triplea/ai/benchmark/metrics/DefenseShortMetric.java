package org.triplea.ai.benchmark.metrics;

import games.strategy.engine.data.GameData;
import games.strategy.engine.data.GamePlayer;
import games.strategy.engine.data.Territory;
import games.strategy.engine.data.Unit;
import games.strategy.engine.data.UnitType;
import games.strategy.triplea.ai.pro.util.ProBattleUtils;
import games.strategy.triplea.attachments.TerritoryAttachment;
import games.strategy.triplea.delegate.Matches;
import games.strategy.triplea.util.TuvCostsCalculator;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import org.triplea.java.collections.IntegerMap;

/**
 * The land threat the enemy projects at {@code players}: the PUs of defenders they lack next turn
 * against the strongest attack on each of their territories (see {@link EnemyReach}), whether or
 * not it comes. Lower is better; what the players project themselves is the enemy's value.
 *
 * <p>The PUs buy the cheapest defender, by Pro AI's strength estimate (two per hit point plus
 * power), until the defense equals the attack. A territory asks for no more than losing it costs.
 */
final class DefenseShortMetric implements Metric {
  /** Rounds a lost territory is taken to stay lost, unless it can be retaken at once. */
  private static final int ROUNDS_LOST = 3;

  /** A lost PU of production is also one the enemy gains. */
  private static final int SWING = 2;

  @Override
  public String id() {
    return "defense_short_land";
  }

  @Override
  public double value(final GameData data, final Collection<GamePlayer> players) {
    final Map<Territory, EnemyReach.Threat> threats = new LinkedHashMap<>();
    players.forEach(player -> threats.putAll(EnemyReach.of(data, player)));
    final GamePlayer anyPlayer = players.iterator().next();
    final IntegerMap<UnitType> costs = new TuvCostsCalculator().getCostsForTuv(anyPlayer);
    final double price = pricePerStrength(costs, anyPlayer);
    return threats.entrySet().stream()
        .filter(e -> !e.getKey().isWater() && players.contains(e.getKey().getOwner()))
        .mapToDouble(
            e -> {
              final Territory t = e.getKey();
              final double missing = missingStrength(t, e.getValue().attackers(), players);
              return missing <= 0
                  ? 0
                  : Math.min(missing * price, costOfLosing(t, missing, players, costs));
            })
        .sum();
  }

  private static double missingStrength(
      final Territory t, final Set<Unit> attackers, final Collection<GamePlayer> players) {
    final List<Unit> defenders =
        t.getUnitCollection()
            .getMatches(
                Matches.unitIsInfrastructure()
                    .negate()
                    .and(unit -> players.contains(unit.getOwner())));
    return ProBattleUtils.estimateStrength(t, attackers, defenders, true)
        - ProBattleUtils.estimateStrength(t, defenders, attackers, false);
  }

  private static double costOfLosing(
      final Territory t,
      final double attackLeft,
      final Collection<GamePlayer> players,
      final IntegerMap<UnitType> costs) {
    if (TerritoryAttachment.get(t).map(TerritoryAttachment::isCapital).orElse(false)) {
      return Double.POSITIVE_INFINITY;
    }
    final int perRound = SWING * TerritoryAttachment.getProduction(t);
    if (canRetake(t, attackLeft, players)) {
      return perRound;
    }
    return ROUNDS_LOST * perRound
        + t.getUnitCollection().getMatches(Matches.unitCanProduceUnits()).stream()
            .map(Unit::getType)
            .mapToInt(costs::getInt)
            .sum();
  }

  /**
   * Whether the land units next door of a single one of the players beat what the attack has left.
   */
  private static boolean canRetake(
      final Territory t, final double attackLeft, final Collection<GamePlayer> players) {
    // shortcut: leaves out planes, landings and tanks from two away; run the reach model from the
    // attacker's side if the discount turns out to matter.
    final Map<GamePlayer, List<Unit>> nextDoor =
        t.getData().getMap().getNeighbors(t, Matches.territoryIsLand()).stream()
            .flatMap(neighbor -> neighbor.getUnits().stream())
            .filter(Matches.unitIsLand().and(Matches.unitIsInfrastructure().negate()))
            .filter(unit -> players.contains(unit.getOwner()))
            .collect(Collectors.groupingBy(Unit::getOwner));
    return nextDoor.values().stream()
        .anyMatch(
            units -> ProBattleUtils.estimateStrength(t, units, List.of(), true) >= attackLeft);
  }

  /** PUs per point of defense strength, of the land unit that gives it cheapest. */
  private static double pricePerStrength(
      final IntegerMap<UnitType> costs, final GamePlayer player) {
    return costs.keySet().stream()
        .filter(type -> costs.getInt(type) > 0)
        .filter(
            type -> {
              final var unit = type.getUnitAttachment();
              return !unit.isInfrastructure()
                  && !unit.isAir()
                  && !unit.isSea()
                  && unit.getDefense(player) > 0;
            })
        .mapToDouble(
            type -> {
              final var unit = type.getUnitAttachment();
              final double power = unit.getDefense(player) * 6.0 / player.getData().getDiceSides();
              return costs.getInt(type) / (2.0 * unit.getHitPoints() + power);
            })
        .min()
        .orElse(0);
  }
}
