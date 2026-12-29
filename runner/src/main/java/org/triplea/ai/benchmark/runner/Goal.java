package org.triplea.ai.benchmark.runner;

import games.strategy.engine.data.GameState;
import games.strategy.engine.data.Territory;
import java.util.List;
import java.util.Map;
import javax.annotation.Nullable;

/**
 * A position's pass or fail: which player must own which territories when the game stops, the least
 * TUV its battles must have won, and the most units of a type the seat may lose in them. The
 * battles are all of the game's, or those at the goal's place, or those where the enemy attacked.
 */
final class Goal {
  private Goal() {}

  static boolean met(final Map<String, List<String>> goal, final GameState data) {
    return goal.entrySet().stream()
        .allMatch(
            e ->
                e.getValue().stream()
                    .map(name -> data.getMap().getTerritoryOrNull(name))
                    .allMatch(t -> t.getOwner().getName().equals(e.getKey())));
  }

  /** The battles the kata's goal counts. */
  static List<Map<String, Object>> counted(
      final Kata kata, final List<Map<String, Object>> battles) {
    return battles.stream()
        .filter(b -> kata.goalPlace() == null || kata.goalPlace().equals(b.get("place")))
        .filter(b -> !kata.goalAttacked() || Boolean.FALSE.equals(b.get("seat_attacks")))
        .toList();
  }

  /** What the enemy lost in a game's {@link BattleLog} battles minus what the seat lost. */
  static int tuvSwing(final List<Map<String, Object>> battles) {
    return battles.stream().mapToInt(b -> lostTuv(b, "enemy") - lostTuv(b, "seat")).sum();
  }

  /** How many units of a type the seat lost in a game's {@link BattleLog} battles. */
  static int seatLost(final List<Map<String, Object>> battles, final String type) {
    return battles.stream()
        .map(b -> (Map<?, ?>) ((Map<?, ?>) b.get("seat")).get("lost"))
        .flatMap(byPlayer -> byPlayer.values().stream())
        .mapToInt(byType -> ((Map<?, ?>) byType).get(type) instanceof Integer n ? n : 0)
        .sum();
  }

  /** Every part of the kata's goal, or null when it has none. */
  @Nullable
  static Boolean met(
      final Kata kata, final GameState data, final List<Map<String, Object>> battles) {
    if (kata.goal().isEmpty() && kata.minTuvSwing() == null && kata.maxLost().isEmpty()) {
      return null;
    }
    final List<Map<String, Object>> counted = counted(kata, battles);
    return met(kata.goal(), data)
        && (kata.minTuvSwing() == null || tuvSwing(counted) >= kata.minTuvSwing())
        && kata.maxLost().entrySet().stream()
            .allMatch(e -> seatLost(counted, e.getKey()) <= e.getValue());
  }

  private static int lostTuv(final Map<String, Object> battle, final String side) {
    return (Integer) ((Map<?, ?>) battle.get(side)).get("lost_tuv");
  }

  /** Fails on a player, territory or unit type the map lacks, before any game starts. */
  static void check(final Kata kata, final GameState data) {
    if (kata.goalPlace() != null && data.getMap().getTerritoryOrNull(kata.goalPlace()) == null) {
      throw new IllegalArgumentException(kata.name() + ": goal: no place " + kata.goalPlace());
    }
    for (final String type : kata.maxLost().keySet()) {
      if (data.getUnitTypeList().getUnitType(type).isEmpty()) {
        throw new IllegalArgumentException(kata.name() + ": goal: no unit type " + type);
      }
    }
    kata.goal()
        .forEach(
            (player, names) -> {
              if (data.getPlayerList().getPlayerId(player) == null) {
                throw new IllegalArgumentException(kata.name() + ": goal: no player " + player);
              }
              for (final String name : names) {
                final Territory territory = data.getMap().getTerritoryOrNull(name);
                if (territory == null || territory.isWater()) {
                  throw new IllegalArgumentException(
                      kata.name() + ": goal: no land territory " + name);
                }
              }
            });
  }
}
