package org.triplea.ai.benchmark.tabulator;

import com.google.gson.JsonObject;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.TreeMap;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.ToIntFunction;
import java.util.stream.IntStream;
import javax.annotation.Nullable;
import org.apache.commons.math3.stat.regression.SimpleRegression;
import org.triplea.ai.benchmark.tabulator.Progress.Lopsided;
import org.triplea.ai.benchmark.tabulator.Progress.Losses;
import org.triplea.ai.benchmark.tabulator.Progress.Overall;
import org.triplea.ai.benchmark.tabulator.Progress.Pooled;
import org.triplea.ai.benchmark.tabulator.Progress.PooledLosses;
import org.triplea.ai.benchmark.tabulator.Progress.PooledRound;
import org.triplea.ai.benchmark.tabulator.Progress.Round;
import org.triplea.ai.benchmark.tabulator.Progress.Seat;
import org.triplea.ai.benchmark.tabulator.Progress.Trend;
import org.triplea.ai.benchmark.tabulator.Stats.Difference;

/** Builds a {@link Progress}: one run against the baseline run, seat by seat and round by round. */
final class ProgressBuilder {
  /** Below this a slope is mostly the noise of its two end points. */
  private static final int MIN_TREND_ROUNDS = 3;

  private ProgressBuilder() {}

  /**
   * One kata seat's games in both runs; {@code baselineScores} and {@code scores} are 0 to 1. The
   * battles are those of each game that recorded them.
   */
  record SeatGames(
      String kata,
      String seat,
      int maxRounds,
      List<TreeMap<Integer, JsonObject>> baseline,
      List<TreeMap<Integer, JsonObject>> games,
      List<Double> baselineScores,
      List<Double> scores,
      Collection<List<Battle>> baselineBattles,
      Collection<List<Battle>> battles) {}

  static Progress build(final int run, final List<SeatGames> seatGames) {
    final List<Seat> seats =
        seatGames.stream()
            .filter(s -> !s.baseline().isEmpty() && !s.games().isEmpty())
            .map(ProgressBuilder::seat)
            .toList();
    return new Progress(run, overall(seats), seats);
  }

  private static Seat seat(final SeatGames s) {
    final Map<String, List<Round>> rounds = new LinkedHashMap<>();
    final Map<String, Trend> trend = new LinkedHashMap<>();
    for (final String metric : Progress.METRICS) {
      if (!hasMetric(s.baseline(), metric) || !hasMetric(s.games(), metric)) {
        continue;
      }
      final List<Round> metricRounds =
          IntStream.rangeClosed(1, s.maxRounds())
              .mapToObj(
                  round ->
                      new Round(
                          round,
                          Stats.difference(
                              gapsAt(s.baseline(), metric, round),
                              gapsAt(s.games(), metric, round)),
                          boardAt(s.baseline(), metric, round)))
              .toList();
      rounds.put(metric, metricRounds);
      final Difference slope =
          Stats.difference(
              slopes(s.baseline(), metric, s.maxRounds()),
              slopes(s.games(), metric, s.maxRounds()));
      if (slope.mean() != null) {
        trend.put(
            metric,
            new Trend(
                slope, metricRounds.stream().mapToDouble(Round::board).average().orElseThrow()));
      }
    }
    final boolean decided =
        s.baselineScores().stream().anyMatch(v -> v != 0.5)
            || s.scores().stream().anyMatch(v -> v != 0.5);
    return new Seat(
        s.kata(),
        s.seat(),
        s.baseline().size(),
        s.games().size(),
        rounds,
        trend,
        decided ? Stats.difference(s.baselineScores(), s.scores()) : null,
        s.baselineBattles().isEmpty() || s.battles().isEmpty()
            ? null
            : new Lopsided(losses(s, b -> true), losses(s, b -> !b.forced())));
  }

  private static Losses losses(final SeatGames s, final Predicate<Battle> counts) {
    final Predicate<Battle> lost =
        counts.and(Battle::isLopsided).and(b -> b.round() <= s.maxRounds());
    final List<Double> baselineTuv = perGame(s.baselineBattles(), lost, Battle::net);
    final List<Double> baselineBattles = perGame(s.baselineBattles(), lost, b -> 1);
    return new Losses(
        Stats.difference(baselineTuv, perGame(s.battles(), lost, Battle::net)),
        Stats.difference(baselineBattles, perGame(s.battles(), lost, b -> 1)),
        Stats.summarize(baselineTuv).mean(),
        Stats.summarize(baselineBattles).mean());
  }

  private static List<Double> perGame(
      final Collection<List<Battle>> games,
      final Predicate<Battle> counts,
      final ToIntFunction<Battle> value) {
    return games.stream()
        .map(battles -> (double) battles.stream().filter(counts).mapToInt(value).sum())
        .toList();
  }

  private static Overall overall(final List<Seat> seats) {
    final Map<String, List<PooledRound>> rounds = new LinkedHashMap<>();
    final Map<String, Pooled> trend = new LinkedHashMap<>();
    for (final String metric : Progress.METRICS) {
      final Map<Integer, List<Difference>> byRound = new TreeMap<>();
      seats.stream()
          .flatMap(s -> s.rounds().getOrDefault(metric, List.of()).stream())
          .filter(r -> r.board() > 0)
          .forEach(
              r ->
                  byRound
                      .computeIfAbsent(r.round(), k -> new ArrayList<>())
                      .add(r.difference().times(100 / r.board())));
      final List<PooledRound> pooledRounds = new ArrayList<>();
      byRound.forEach(
          (round, differences) -> {
            final Pooled pooled = pooled(differences);
            if (pooled != null) {
              pooledRounds.add(new PooledRound(round, pooled));
            }
          });
      rounds.put(metric, pooledRounds);
      final Pooled pooledTrend =
          pooled(
              seats.stream()
                  .map(s -> s.trend().get(metric))
                  .filter(t -> t != null && t.board() > 0)
                  .map(t -> t.difference().times(100 / t.board()))
                  .toList());
      if (pooledTrend != null) {
        trend.put(metric, pooledTrend);
      }
    }
    return new Overall(
        rounds,
        trend,
        pooled(
            seats.stream()
                .map(Seat::score)
                .filter(Objects::nonNull)
                .map(d -> d.times(100))
                .toList()),
        pooledLosses(seats, Lopsided::all),
        pooledLosses(seats, Lopsided::unforced));
  }

  @Nullable
  private static PooledLosses pooledLosses(
      final List<Seat> seats, final Function<Lopsided, Losses> which) {
    final List<Losses> losses =
        seats.stream().map(Seat::lopsided).filter(Objects::nonNull).map(which).toList();
    final Pooled tuv = pooled(losses.stream().map(Losses::tuv).toList());
    final Pooled battles = pooled(losses.stream().map(Losses::battles).toList());
    return tuv == null || battles == null
        ? null
        : new PooledLosses(
            tuv,
            battles,
            losses.stream().mapToDouble(Losses::baselineTuv).average().orElseThrow(),
            losses.stream().mapToDouble(Losses::baselineBattles).average().orElseThrow());
  }

  @Nullable
  private static Pooled pooled(final List<Difference> differences) {
    final List<Difference> known = differences.stream().filter(d -> d.ci() != null).toList();
    return known.isEmpty() ? null : new Pooled(known.size(), Stats.meanOf(known));
  }

  private static boolean hasMetric(
      final List<TreeMap<Integer, JsonObject>> games, final String metric) {
    return games.stream().allMatch(g -> g.values().stream().allMatch(s -> metrics(s).has(metric)));
  }

  /** Each game's gap at the end of a round, or its final gap when it ended before. */
  private static List<Double> gapsAt(
      final List<TreeMap<Integer, JsonObject>> games, final String metric, final int round) {
    return games.stream().map(g -> value(atOrBefore(g, round), metric, "gap")).toList();
  }

  private static double boardAt(
      final List<TreeMap<Integer, JsonObject>> games, final String metric, final int round) {
    return games.stream()
        .map(g -> atOrBefore(g, round))
        .mapToDouble(s -> value(s, metric, "seat") + value(s, metric, "enemy"))
        .average()
        .orElseThrow();
  }

  /** Each game's least-squares change in gap per round, over the rounds it really played. */
  private static List<Double> slopes(
      final List<TreeMap<Integer, JsonObject>> games, final String metric, final int maxRounds) {
    return games.stream()
        .map(g -> g.headMap(maxRounds, true))
        .filter(g -> g.size() >= MIN_TREND_ROUNDS)
        .map(
            g -> {
              final SimpleRegression line = new SimpleRegression();
              g.forEach((round, snapshot) -> line.addData(round, value(snapshot, metric, "gap")));
              return line.getSlope();
            })
        .toList();
  }

  private static JsonObject atOrBefore(final TreeMap<Integer, JsonObject> game, final int round) {
    return game.floorEntry(round).getValue();
  }

  private static JsonObject metrics(final JsonObject snapshot) {
    return snapshot.getAsJsonObject("metrics");
  }

  private static double value(final JsonObject snapshot, final String metric, final String field) {
    return metrics(snapshot).getAsJsonObject(metric).get(field).getAsDouble();
  }
}
