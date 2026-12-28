package org.triplea.ai.benchmark.tabulator;

import static org.assertj.core.api.Assertions.assertThat;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.junit.jupiter.api.Test;

class BattleTest {
  @Test
  void netIsWhatTheSeatLostBeyondWhatItKilled() {
    final Battle battle = battle(4, 100, null, true);

    assertThat(battle.net()).isEqualTo(24 - 9);
    assertThat(battle.isLopsided()).isTrue();
    assertThat(battle.round()).as("counted from the kata's first round").isEqualTo(2);
    assertThat(battle.lost()).isEqualTo("1 carrier, 3 fighter");
  }

  @Test
  void aHealthyPowerWasNotForced() {
    assertThat(battle(4, 25, null, true).forced()).isFalse();
    assertThat(battle(4, 100, 6, true).forced()).as("capital falls in two rounds").isFalse();
  }

  @Test
  void aCorneredPowerWasForced() {
    assertThat(battle(4, 100, 5, true).forced()).as("capital falls next round").isTrue();
    assertThat(battle(4, 24, null, true).forced()).as("under a quarter left").isTrue();
    assertThat(battle(1, 100, null, false).forced()).as("no turn before it").isTrue();
  }

  @Test
  void aSeatThatLostNothingHasNoPower() {
    final String side =
        "{'lost_tuv': 0, 'lost': {}, 'power': null, 'power_moved': false, 'power_tuv': null,"
            + " 'power_start_tuv': null, 'capital_falls': null}";

    final Battle battle = Battle.of(json(4, side), 0);

    assertThat(battle.power()).isNull();
    assertThat(battle.net()).isEqualTo(-9);
    assertThat(battle.forced()).isFalse();
  }

  /** The Germans, who started with 100 TUV, lose 24 and kill 9; the kata starts in round 3. */
  private static Battle battle(
      final int round, final int tuv, final Integer capitalFalls, final boolean moved) {
    final String side =
        String.format(
            "{'lost_tuv': 24, 'lost': {'Germans': {'fighter': 2, 'carrier': 1},"
                + " 'Italians': {'fighter': 1}}, 'power': 'Germans', 'power_moved': %s,"
                + " 'power_tuv': %d, 'power_start_tuv': 100, 'capital_falls': %s}",
            moved, tuv, capitalFalls);
    return Battle.of(json(round, side), 2);
  }

  private static JsonObject json(final int round, final String seat) {
    return JsonParser.parseString(
            String.format(
                "{'round': %d, 'place': '5 Sea Zone', 'water': true, 'attacker': 'British',"
                    + " 'seat_attacks': false, 'seat': %s,"
                    + " 'enemy': {'lost_tuv': 9, 'lost': {'British': {'infantry': 3}}}}",
                round, seat))
        .getAsJsonObject();
  }
}
