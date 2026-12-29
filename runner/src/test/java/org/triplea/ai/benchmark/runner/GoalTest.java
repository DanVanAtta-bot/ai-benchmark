package org.triplea.ai.benchmark.runner;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class GoalTest {
  private static final List<Map<String, Object>> LOST_TWO_CARRIERS_AT_SEA_AND_A_TANK_ON_LAND =
      List.of(
          battle("Sea", false, 28, Map.of("carrier", 2)),
          battle("Land", true, 5, Map.of("armour", 1)));

  @Test
  void aGoalWithAPlaceCountsOnlyTheBattlesThere() {
    assertThat(met("{place: Land, max_lost: {carrier: 1}}")).isTrue();
    assertThat(met("{place: Sea, max_lost: {carrier: 1}}")).isFalse();
    assertThat(met("{place: Land, tuv_swing: -5}")).isTrue();
    assertThat(met("{place: Sea, tuv_swing: -5}")).isFalse();
  }

  @Test
  void aGoalWithoutAPlaceCountsEveryBattle() {
    assertThat(met("{tuv_swing: -33}")).isTrue();
    assertThat(met("{tuv_swing: -32}")).isFalse();
  }

  @Test
  void anAttackedGoalLeavesOutTheBattlesTheSeatStarted() {
    assertThat(met("{attacked: true, max_lost: {armour: 0}}")).isTrue();
    assertThat(met("{attacked: true, max_lost: {carrier: 0}}")).isFalse();
  }

  @Test
  void aPlaceAloneAsksNothing() {
    assertThatThrownBy(() -> met("{place: Sea}")).hasMessageContaining("goal.place goes with");
  }

  private static Boolean met(final String goal) {
    final Kata kata =
        new KataParser(List.of("Hard 16"), List.of("tuv"))
            .parse(
                Path.of("/kata/tiny"),
                "start: {map: game.xml}\nseats: [Axis]\nlimits: {rounds: 1}\ngoal: " + goal);
    return Goal.met(kata, null, LOST_TWO_CARRIERS_AT_SEA_AND_A_TANK_ON_LAND);
  }

  private static Map<String, Object> battle(
      final String place,
      final boolean seatAttacks,
      final int lostTuv,
      final Map<String, Integer> lost) {
    return Map.of(
        "place",
        place,
        "seat_attacks",
        seatAttacks,
        "seat",
        Map.of("lost_tuv", lostTuv, "lost", Map.of("Germans", lost)),
        "enemy",
        Map.of("lost_tuv", 0, "lost", Map.of()));
  }
}
