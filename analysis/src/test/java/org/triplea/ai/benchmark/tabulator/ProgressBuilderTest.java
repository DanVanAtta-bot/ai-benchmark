package org.triplea.ai.benchmark.tabulator;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.util.List;
import java.util.TreeMap;
import org.junit.jupiter.api.Test;

class ProgressBuilderTest {
  @Test
  void eachRoundIsTheDifferenceFromTheBaselineInTheSameSeat() {
    final Progress progress =
        progress(
            3, List.of(game(-50, -60, -70), game(-52, -62, -72)), List.of(game(-51, -51, -51)));

    final Progress.Seat seat = progress.seats().get(0);
    assertThat(seat.rounds().get("tuv"))
        .extracting(r -> r.difference().mean())
        .containsExactly(0.0, 10.0, 20.0);
    assertThat(seat.trend().get("tuv").difference().mean()).isCloseTo(10.0, within(1e-9));
  }

  @Test
  void aGameDecidedEarlyKeepsItsFinalGapInLaterRounds() {
    final Progress progress = progress(3, List.of(game(0, 0, 0)), List.of(game(10, 90)));

    assertThat(progress.seats().get(0).rounds().get("tuv"))
        .extracting(r -> r.difference().mean())
        .containsExactly(10.0, 90.0, 90.0);
  }

  @Test
  void roundsPastTheShorterRunAreNotCompared() {
    final Progress progress = progress(2, List.of(game(0, 0)), List.of(game(1, 2, 500)));

    assertThat(progress.seats().get(0).rounds().get("tuv")).hasSize(2);
    assertThat(progress.seats().get(0).trend()).isEmpty();
  }

  @Test
  void overallIsAShareOfTheBoardSoABigMapWeighsNoMoreThanASmallOne() {
    final Progress progress =
        ProgressBuilder.build(
            1,
            List.of(
                seat(
                    "small", 1, List.of(on(100, 0), on(100, 0)), List.of(on(100, 10), on(100, 10))),
                seat(
                    "big",
                    1,
                    List.of(on(1000, 0), on(1000, 0)),
                    List.of(on(1000, -100), on(1000, -100)))));

    final Progress.Pooled first = progress.overall().rounds().get("tuv").get(0).pooled();
    assertThat(first.seats()).isEqualTo(2);
    assertThat(first.difference().mean()).isCloseTo(0.0, within(1e-9));
  }

  @Test
  void aSeatNoRunDecidedHasNoScore() {
    assertThat(progress(1, List.of(game(0)), List.of(game(5))).seats().get(0).score()).isNull();
  }

  private static Progress progress(
      final int maxRounds,
      final List<TreeMap<Integer, JsonObject>> baseline,
      final List<TreeMap<Integer, JsonObject>> games) {
    return ProgressBuilder.build(1, List.of(seat("k", maxRounds, baseline, games)));
  }

  private static ProgressBuilder.SeatGames seat(
      final String kata,
      final int maxRounds,
      final List<TreeMap<Integer, JsonObject>> baseline,
      final List<TreeMap<Integer, JsonObject>> games) {
    return new ProgressBuilder.SeatGames(
        kata,
        "Axis",
        maxRounds,
        baseline,
        games,
        baseline.stream().map(g -> 0.5).toList(),
        games.stream().map(g -> 0.5).toList());
  }

  /** A game with the given gap at the end of each round, on a board of 200. */
  private static TreeMap<Integer, JsonObject> game(final double... gaps) {
    final TreeMap<Integer, JsonObject> game = new TreeMap<>();
    for (final double gap : gaps) {
      game.put(game.size() + 1, snapshot(200, gap));
    }
    return game;
  }

  private static TreeMap<Integer, JsonObject> on(final double board, final double gap) {
    final TreeMap<Integer, JsonObject> game = new TreeMap<>();
    game.put(1, snapshot(board, gap));
    return game;
  }

  private static JsonObject snapshot(final double board, final double gap) {
    return JsonParser.parseString(
            String.format(
                "{\"metrics\": {\"tuv\": {\"seat\": %f, \"enemy\": %f, \"gap\": %f}}}",
                (board + gap) / 2, (board - gap) / 2, gap))
        .getAsJsonObject();
  }
}
