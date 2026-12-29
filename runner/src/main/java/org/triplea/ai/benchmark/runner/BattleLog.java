package org.triplea.ai.benchmark.runner;

import games.strategy.engine.data.GameData;
import games.strategy.engine.data.GamePlayer;
import games.strategy.engine.data.Territory;
import games.strategy.engine.data.Unit;
import games.strategy.engine.data.UnitType;
import games.strategy.engine.framework.GameDataManager;
import games.strategy.engine.history.Event;
import games.strategy.engine.history.HistoryNode;
import games.strategy.engine.history.Round;
import games.strategy.engine.history.Step;
import games.strategy.triplea.attachments.TerritoryAttachment;
import games.strategy.triplea.delegate.Matches;
import games.strategy.triplea.util.TuvCostsCalculator;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.NavigableSet;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.UUID;
import java.util.function.Predicate;
import java.util.stream.Stream;
import javax.annotation.Nullable;
import javax.swing.tree.TreeNode;
import org.triplea.ai.benchmark.runner.BenchmarkMain.Sides;
import org.triplea.java.collections.IntegerMap;

/**
 * What each battle of a finished game cost both sides, read from the history in its save, so games
 * recorded earlier can be read too. A battle's losses are the units on the board before it and not
 * after, cargo included. Bombing raids are left out: they trade planes for production, not units.
 */
final class BattleLog {
  private final GameData data;
  private final Sides sides;

  /** What each player's units cost at the battle being read; technology changes it. */
  private final Map<GamePlayer, IntegerMap<UnitType>> costs = new HashMap<>();

  /** Per player, the rounds in which its capital fell; it can fall again after a liberation. */
  private final Map<String, NavigableSet<Integer>> capitalFalls = new HashMap<>();

  private final Map<String, Boolean> holdsCapital = new HashMap<>();

  /** Who has had a turn since the kata's start; what the others lose was set up for them. */
  private final Set<GamePlayer> moved = new HashSet<>();

  private BattleLog(final GameData data, final String seat) {
    this.data = data;
    this.sides = Sides.of(data, seat);
  }

  /** The events in a game's history so far; a kata that starts from a save has some. */
  static int countEvents(final GameData data) {
    return events(data).size();
  }

  /** The events in a game's history before one of its steps. */
  static int countEventsBefore(final Step step) {
    return (int)
        nodes((HistoryNode) step.getRoot())
            .takeWhile(node -> node != step)
            .filter(BattleLog::isStepEvent)
            .count();
  }

  /** The battles of {@code save} in order, leaving out the first {@code skip} events. */
  static List<Map<String, Object>> read(final Path save, final String seat, final int skip) {
    final GameData data =
        GameDataManager.loadGame(save)
            .orElseThrow(() -> new IllegalArgumentException("Cannot load " + save));
    return new BattleLog(data, seat).battles(skip);
  }

  private List<Map<String, Object>> battles(final int skip) {
    data.getHistory().enableSeeking(null);
    data.getHistory().gotoNode((HistoryNode) data.getHistory().getRoot());
    final Map<UUID, Unit> start = board();
    noteCapitals(0);
    final List<Map<String, Object>> battles = new ArrayList<>();
    final List<Event> events = events(data);
    for (final Event event : events.subList(skip, events.size())) {
      final Step step = (Step) event.getParent();
      final int round = ((Round) step.getParent()).getRoundNo();
      final boolean isBattle = isBattle(event);
      if (!step.getStepName().contains("Bid")) {
        step.getPlayerId().ifPresent(moved::add);
      }
      if (isBattle) {
        data.getHistory().gotoStartOfNode(event);
      }
      final Map<UUID, Unit> before = isBattle ? board() : Map.of();
      data.getHistory().gotoNode(event);
      noteCapitals(round);
      if (isBattle) {
        costs.clear();
        final Map<UUID, Unit> after = board();
        final List<Unit> lost =
            before.values().stream().filter(unit -> !after.containsKey(unit.getId())).toList();
        final Map<String, Object> battle = new LinkedHashMap<>();
        final Territory place = (Territory) event.getRenderingData();
        final GamePlayer attacker = step.getPlayerId().orElseThrow();
        battle.put("round", round);
        battle.put("place", place.getName());
        battle.put("water", place.isWater());
        battle.put("attacker", attacker.getName());
        battle.put("seat_attacks", sides.seat().contains(attacker));
        battle.put("seat", side(lost, sides.seat()::contains, start, before));
        battle.put("enemy", side(lost, p -> !sides.seat().contains(p), start, before));
        battles.add(battle);
      }
    }
    battles.forEach(this::putCapitalFalls);
    return battles;
  }

  /** One side's losses, and how the power that lost the most stood before the battle. */
  private Map<String, Object> side(
      final List<Unit> allLost,
      final Predicate<GamePlayer> isOnSide,
      final Map<UUID, Unit> start,
      final Map<UUID, Unit> before) {
    final Map<String, Map<String, Integer>> units = new TreeMap<>();
    final IntegerMap<GamePlayer> tuv = new IntegerMap<>();
    for (final Unit unit : allLost) {
      if (isOnSide.test(unit.getOwner())) {
        tuv.add(unit.getOwner(), cost(unit));
        units
            .computeIfAbsent(unit.getOwner().getName(), name -> new TreeMap<>())
            .merge(unit.getType().getName(), 1, Integer::sum);
      }
    }
    final Map<String, Object> side = new LinkedHashMap<>();
    side.put("lost_tuv", tuv.totalValues());
    side.put("lost", units);
    final GamePlayer power =
        tuv.keySet().stream().max(Comparator.comparingInt(tuv::getInt)).orElse(null);
    side.put("power", power == null ? null : power.getName());
    side.put("power_moved", moved.contains(power));
    side.put("power_tuv", tuv(before, power));
    side.put("power_start_tuv", tuv(start, power));
    return side;
  }

  @Nullable
  private Integer tuv(final Map<UUID, Unit> board, @Nullable final GamePlayer power) {
    return power == null
        ? null
        : board.values().stream()
            .filter(unit -> unit.getOwner().equals(power))
            .mapToInt(this::cost)
            .sum();
  }

  private int cost(final Unit unit) {
    return costs
        .computeIfAbsent(unit.getOwner(), new TuvCostsCalculator()::getCostsForTuv)
        .getInt(unit.getType());
  }

  private void noteCapitals(final int round) {
    for (final GamePlayer player : data.getPlayerList().getPlayers()) {
      final var capitals = TerritoryAttachment.getAllCapitals(player, data.getMap());
      final boolean holds = capitals.stream().anyMatch(t -> t.getOwner().equals(player));
      if (Boolean.TRUE.equals(holdsCapital.put(player.getName(), holds)) && !holds) {
        capitalFalls.computeIfAbsent(player.getName(), name -> new TreeSet<>()).add(round);
      }
    }
  }

  /** The first round, from the battle's own on, in which the power's capital falls, or null. */
  @SuppressWarnings("unchecked")
  private void putCapitalFalls(final Map<String, Object> battle) {
    for (final String name : List.of("seat", "enemy")) {
      final var side = (Map<String, Object>) battle.get(name);
      final NavigableSet<Integer> falls =
          capitalFalls.getOrDefault((String) side.get("power"), Collections.emptyNavigableSet());
      side.put("capital_falls", falls.ceiling((Integer) battle.get("round")));
    }
  }

  /** Every unit that fights, by id. */
  private Map<UUID, Unit> board() {
    final Map<UUID, Unit> units = new HashMap<>();
    for (final Territory territory : data.getMap().getTerritories()) {
      territory
          .getUnitCollection()
          .getMatches(Matches.unitIsInfrastructure().negate())
          .forEach(unit -> units.put(unit.getId(), unit));
    }
    return units;
  }

  private static List<Event> events(final GameData data) {
    return nodes((HistoryNode) data.getHistory().getRoot())
        .filter(BattleLog::isStepEvent)
        .map(Event.class::cast)
        .toList();
  }

  /** Every node of a history, in the order things happened. */
  static Stream<TreeNode> nodes(final HistoryNode root) {
    return Collections.list(root.preorderEnumeration()).stream();
  }

  private static boolean isStepEvent(final TreeNode node) {
    return node instanceof Event && node.getParent() instanceof Step;
  }

  private static boolean isBattle(final Event event) {
    return event.getDescription().startsWith("Battle in ")
        || event.getDescription().startsWith("Air Battle in ");
  }
}
