package org.triplea.ai.benchmark.tabulator;

import java.util.List;
import java.util.Map;
import javax.annotation.Nullable;
import org.triplea.ai.benchmark.tabulator.Stats.Difference;

/**
 * How one run moves away from the first run, round by round: is the AI under test doing better than
 * the baseline AI did in the same seat, and is it pulling further ahead? {@code run} is its index
 * in {@link Scorecard#runs()}.
 */
record Progress(int run, Overall overall, List<Seat> seats) {
  /** The metrics that say early whether a game goes better: unit value and production. */
  static final List<String> METRICS = List.of("tuv", "income");

  /** The round a comparison is read at first; a kata that ends sooner is read at its last. */
  static final int KEY_ROUND = 3;

  /**
   * One kata seat. {@code rounds} and {@code trend} are per metric, {@code trend} being the
   * difference in the gap's change per round. {@code score} is null when neither run decided a
   * game, {@code lopsided} when either didn't record its battles.
   */
  record Seat(
      String kata,
      String seat,
      int baselineGames,
      int games,
      Map<String, List<Round>> rounds,
      Map<String, Trend> trend,
      @Nullable Difference score,
      @Nullable Lopsided lopsided) {}

  /**
   * The difference in mean gap at the end of a round, counted from the kata's first. A game that
   * was decided earlier counts with its final gap. {@code board} is the baseline's mean total of
   * both sides, the scale that makes maps comparable.
   */
  record Round(int round, Difference difference, double board) {}

  record Trend(Difference difference, double board) {}

  /**
   * The kata seats' mean, each weighing the same, as a percentage of the board; score in points,
   * lopsided losses in TUV and battles.
   */
  record Overall(
      Map<String, List<PooledRound>> rounds,
      Map<String, Pooled> trend,
      @Nullable Pooled score,
      @Nullable PooledLosses lopsided,
      @Nullable PooledLosses unforced) {}

  /** What the seat lost a game in {@link Battle#isLopsided lopsided} battles, forced or not. */
  record Lopsided(Losses all, Losses unforced) {}

  /** Per game: the net TUV lost, how many battles, and the baseline's mean of both. */
  record Losses(Difference tuv, Difference battles, double baselineTuv, double baselineBattles) {}

  record PooledLosses(Pooled tuv, Pooled battles, double baselineTuv, double baselineBattles) {}

  record PooledRound(int round, Pooled pooled) {}

  /** {@code seats} says how many kata seats the mean covers. */
  record Pooled(int seats, Difference difference) {}
}
