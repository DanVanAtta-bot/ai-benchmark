package org.triplea.ai.benchmark.runner;

import games.strategy.engine.data.GameState;
import games.strategy.engine.data.Territory;
import java.util.List;
import java.util.Map;

/**
 * A position's pass or fail: which player must own which territories when the game stops, and the
 * least TUV its battles must have won.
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

  /** What the enemy lost in a game's {@link BattleLog} battles minus what the seat lost. */
  static int tuvSwing(final List<Map<String, Object>> battles) {
    return battles.stream().mapToInt(b -> lostTuv(b, "enemy") - lostTuv(b, "seat")).sum();
  }

  private static int lostTuv(final Map<String, Object> battle, final String side) {
    return (Integer) ((Map<?, ?>) battle.get(side)).get("lost_tuv");
  }

  /** Fails on a player or territory the map lacks, before any game starts. */
  static void check(final Kata kata, final GameState data) {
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
