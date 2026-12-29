package org.triplea.ai.benchmark.runner;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import games.strategy.engine.data.GameData;
import games.strategy.engine.data.GamePlayer;
import games.strategy.engine.data.Territory;
import games.strategy.engine.data.Unit;
import games.strategy.engine.history.HistoryNode;
import games.strategy.engine.history.Round;
import games.strategy.engine.history.Step;
import games.strategy.triplea.Constants;
import games.strategy.triplea.attachments.TerritoryAttachment;
import games.strategy.triplea.delegate.Matches;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.function.Predicate;

/** A saved game as text, short enough to read and plan a turn from. */
final class SaveSummary {
  /** Events in which nobody does anything. */
  private static final Set<String> NOISE =
      Set.of("Game Loaded", "Recording Battle Statistics", "Cleaning up during movement phase");

  private SaveSummary() {}

  /**
   * Whose turn it is, every player and territory, and what happened since that player's last turn.
   */
  static List<String> of(final GameData data) {
    final PlayTurn.Turn turn = PlayTurn.Turn.next(data);
    final List<String> lines = new ArrayList<>();
    lines.add(
        String.format(
            "%s, round %d: %s (step %s)",
            turn.player().getName(),
            turn.round(),
            data.getSequence().getStep().getDisplayName(),
            data.getSequence().getStep().getName()));
    lines.add("");
    lines.add("BOARD (* = next to an enemy, number = production)");
    for (final GamePlayer player : data.getPlayerList().getPlayers()) {
      final List<Territory> owned = territories(data, Matches.isTerritoryOwnedBy(player));
      lines.add(
          String.format(
              "%s (%s): %d PUs, production %d",
              player.getName(),
              String.join("+", data.getAllianceTracker().getAlliancesPlayerIsIn(player)),
              player.getResources().getQuantity(Constants.PUS),
              owned.stream().mapToInt(TerritoryAttachment::getProduction).sum()));
      if (!player.getUnits().isEmpty()) {
        lines.add("  to place: " + text(StartPosition.entry(player).get("u"), player));
      }
      owned.forEach(territory -> lines.add(line(territory, player)));
    }
    lines.add("Neutral and sea, where there are units");
    territories(data, t -> t.getOwner().isNull() && !t.getUnitCollection().isEmpty())
        .forEach(t -> lines.add(line(t, t.getUnitCollection().iterator().next().getOwner())));
    lines.add("");
    lines.add("SINCE THE LAST TURN OF " + turn.player().getName());
    final List<String> events = sinceLastTurn(data, turn.player());
    lines.addAll(events.isEmpty() ? List.of("nothing") : events);
    return lines;
  }

  /** The last turn in the history, which is the player's: every purchase, move and battle. */
  static List<String> turn(final GameData data, final GamePlayer player) {
    final List<Step> steps = steps(data);
    return events(steps.subList(turnStart(steps, player), steps.size()));
  }

  /** Everything since the player's last turn, or since the start, with what it did this turn. */
  static List<String> sinceLastTurn(final GameData data, final GamePlayer player) {
    final List<Step> steps = steps(data);
    int from = turnStart(steps, player);
    while (from > 0
        && !(steps.get(from - 1).getPlayerId().filter(player::equals).isPresent()
            && !StartPosition.isBidStep(steps.get(from - 1).getStepName()))) {
      from--;
    }
    return events(steps.subList(from, steps.size()));
  }

  /** Where the player's turn starts, if the history ends in it; else the end of the history. */
  private static int turnStart(final List<Step> steps, final GamePlayer player) {
    int start = steps.size();
    while (start > 0 && steps.get(start - 1).getPlayerId().filter(player::equals).isPresent()) {
      start--;
    }
    return start;
  }

  private static List<Step> steps(final GameData data) {
    return BattleLog.nodes((HistoryNode) data.getHistory().getRoot())
        .filter(Step.class::isInstance)
        .map(Step.class::cast)
        .toList();
  }

  private static List<String> events(final List<Step> steps) {
    final List<String> lines = new ArrayList<>();
    for (final Step step : steps) {
      final List<HistoryNode> events =
          children(step).stream().filter(event -> !NOISE.contains(event.getTitle())).toList();
      if (events.isEmpty()) {
        continue;
      }
      lines.add(
          String.format(
              "Round %d, %s, %s",
              ((Round) step.getParent()).getRoundNo(),
              step.getPlayerId().map(GamePlayer::getName).orElse("nobody"),
              step.getTitle()));
      for (final HistoryNode event : events) {
        lines.add("  " + event.getTitle());
        children(event).forEach(child -> lines.add("    " + child.getTitle()));
      }
    }
    return lines;
  }

  private static List<HistoryNode> children(final HistoryNode node) {
    return Collections.list(node.children()).stream().map(HistoryNode.class::cast).toList();
  }

  private static List<Territory> territories(
      final GameData data, final Predicate<Territory> which) {
    return data.getMap().getTerritories().stream().filter(which).toList();
  }

  private static String line(final Territory territory, final GamePlayer holder) {
    final JsonObject entry = StartPosition.entry(territory, unit -> true);
    final int damage =
        territory.getUnitCollection().getUnits().stream().mapToInt(Unit::getUnitDamage).sum();
    return (isNextToEnemy(territory, holder) ? "* " : "  ")
        + territory.getName()
        + (territory.isWater() ? "" : " " + TerritoryAttachment.getProduction(territory))
        // Units only, so whose they are isn't told by the heading it is under
        + (territory.getOwner().equals(holder) ? "" : " (" + holder.getName() + ")")
        + ": "
        + text(entry.get("u"), holder)
        + (entry.has("cargo") ? "; loaded: " + text(entry.get("cargo"), holder) : "")
        + (damage > 0 ? "; bombing damage " + damage : "");
  }

  static boolean isNextToEnemy(final Territory territory, final GamePlayer holder) {
    return territory.getData().getMap().getNeighbors(territory).stream()
        .anyMatch(
            Matches.isTerritoryEnemyAndNotUnownedWater(holder)
                .and(t -> !t.getOwner().isNull())
                .or(Matches.territoryHasEnemyUnits(holder)));
  }

  /**
   * {@code infantry 3, armour 1}; units of other owners than the holder keep their owner's name.
   */
  private static String text(final JsonElement units, final GamePlayer holder) {
    return Objects.toString(units)
        .replace(holder.getName() + "|", "")
        .replaceAll("[{}\\[\\]\"]", "")
        .replace("by:", "")
        .replace("u:", "")
        .replace(":", " ")
        .replace(",", ", ")
        .replace("|", " ");
  }
}
