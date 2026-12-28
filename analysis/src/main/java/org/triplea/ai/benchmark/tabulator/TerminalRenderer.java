package org.triplea.ai.benchmark.tabulator;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import javax.annotation.Nullable;
import org.triplea.ai.benchmark.tabulator.Scorecard.Box;
import org.triplea.ai.benchmark.tabulator.Scorecard.Cell;
import org.triplea.ai.benchmark.tabulator.Scorecard.StepDetail;
import org.triplea.ai.benchmark.tabulator.Scorecard.Tally;
import org.triplea.ai.benchmark.tabulator.Scorecard.Team;
import org.triplea.ai.benchmark.tabulator.Stats.Difference;
import org.triplea.ai.benchmark.tabulator.Stats.Summary;

/**
 * Plain text: a summary, which for several runs is their {@link Progress} against the first, and
 * the full box scores, one per kata seat.
 */
final class TerminalRenderer {
  private static final int LABEL = 30;
  private static final int RECORD = 17;
  private static final int SCORE = 14;
  private static final int CELL = 22;
  private static final int DETAIL_ROWS = 15;
  private static final int KATA = 26;
  private static final int SEAT = 9;
  private static final int METRIC = 8;
  private static final int ROUND = 9;
  private static final int PROGRESS_CELL = 18;

  private TerminalRenderer() {}

  /**
   * With one run, its mean final gap per kata seat. With more, how each later run does against run
   * 1, the baseline.
   */
  static String summary(final Scorecard card) {
    final StringBuilder out = new StringBuilder();
    if (card.progress().isEmpty()) {
      out.append("Summary (primary metric: mean final gap ±95% CI; n: games)\n");
      runs(out, card);
      out.append(pad("kata", KATA)).append(pad("seat", SEAT)).append("metric\n");
      for (final Box box : card.series()) {
        final String metric = box.primaryMetric();
        final Team team = box.teams().get(0);
        out.append(pad(box.kata(), KATA))
            .append(pad(box.seat(), SEAT))
            .append(pad(metric, METRIC))
            .append(summary(team.cells().get(metric).gap()))
            .append(n(team))
            .append('\n');
      }
      return out.toString();
    }
    out.append("Each run against run 1, the baseline, seat by seat (±95% CI, * CI excludes 0)\n");
    runs(out, card);
    card.progress().forEach(p -> out.append('\n').append(progress(p, card)));
    return out.toString();
  }

  static String progress(final Progress progress, final Scorecard card) {
    final StringBuilder out = new StringBuilder();
    final Progress.Overall overall = progress.overall();
    out.append(String.format("run %d - run 1: ", progress.run() + 1))
        .append(card.runs().get(progress.run()).label())
        .append('\n');
    if (progress.seats().isEmpty()) {
      return out.append("  no kata seat was played in both runs\n").toString();
    }
    out.append("  mean over kata seats, in % of the TUV or production on the board\n")
        .append(pad("  round", ROUND))
        .append(pad("TUV", PROGRESS_CELL))
        .append(pad("production", PROGRESS_CELL))
        .append("seats\n");
    final List<Progress.PooledRound> tuv = overall.rounds().getOrDefault("tuv", List.of());
    final Map<Integer, Progress.Pooled> income =
        overall.rounds().getOrDefault("income", List.of()).stream()
            .collect(Collectors.toMap(Progress.PooledRound::round, Progress.PooledRound::pooled));
    tuv.forEach(
        r ->
            out.append(pad("  " + r.round(), ROUND))
                .append(pad(pooled(r.pooled()), PROGRESS_CELL))
                .append(pad(pooled(income.get(r.round())), PROGRESS_CELL))
                .append(r.pooled().seats())
                .append('\n'));
    out.append(pad("  trend", ROUND))
        .append(pad(pooled(overall.trend().get("tuv")), PROGRESS_CELL))
        .append(pad(pooled(overall.trend().get("income")), PROGRESS_CELL))
        .append(seats(overall.trend().get("tuv")))
        .append("  gained per round\n")
        .append(pad("  score", ROUND))
        .append(pad(pooled(overall.score()), 2 * PROGRESS_CELL))
        .append(seats(overall.score()))
        .append("  points of win rate, a game nobody won counting half\n");
    lossRow(out, "lopsided", overall.lopsided(), "in battles lost by 15 or more, lower is better");
    lossRow(out, "unforced", overall.unforced(), "without those it had no way out of");
    out.append('\n');
    out.append("  ")
        .append(pad("kata", KATA))
        .append(pad("seat", SEAT))
        .append(pad("round", 6))
        .append(pad("TUV", PROGRESS_CELL))
        .append(pad("production", PROGRESS_CELL))
        .append(pad("TUV/round", PROGRESS_CELL))
        .append(pad("prod/round", PROGRESS_CELL))
        .append(pad("score", SCORE))
        .append("games\n");
    progress.seats().forEach(seat -> seatRow(out, seat));
    return out.toString();
  }

  /** TUV and battles a game, where the rows above are shares of the board. */
  private static void lossRow(
      final StringBuilder out,
      final String label,
      @Nullable final Progress.PooledLosses losses,
      final String meaning) {
    out.append(pad("  " + label, ROUND + 2));
    if (losses == null) {
      out.append("-  battles not recorded in both runs, see README.md\n");
      return;
    }
    out.append(
        String.format(
            "%s TUV, %s battles a game (run 1: %.1f, %.1f), %d seats, %s%n",
            pooled(losses.tuv()),
            pooled(losses.battles()),
            losses.baselineTuv(),
            losses.baselineBattles(),
            losses.tuv().seats(),
            meaning));
  }

  /** Every round of every kata seat, where the summary shows one. */
  private static String roundRows(final Progress progress) {
    final StringBuilder out =
        new StringBuilder(
"""

  by round
""");
    for (final Progress.Seat seat : progress.seats()) {
      seat.rounds()
          .forEach(
              (metric, rounds) -> {
                out.append("  ")
                    .append(pad(seat.kata(), KATA))
                    .append(pad(seat.seat(), SEAT))
                    .append(pad(metric, METRIC));
                rounds.forEach(r -> out.append(pad(signed(r.difference()), PROGRESS_CELL)));
                out.append('\n');
              });
    }
    return out.toString();
  }

  private static void seatRow(final StringBuilder out, final Progress.Seat seat) {
    final int last = seat.rounds().values().stream().mapToInt(List::size).max().orElse(0);
    final int key = Math.min(Progress.KEY_ROUND, last);
    out.append("  ")
        .append(pad(seat.kata(), KATA))
        .append(pad(seat.seat(), SEAT))
        .append(pad(String.valueOf(key), 6));
    Progress.METRICS.forEach(
        m -> {
          final List<Progress.Round> rounds = seat.rounds().get(m);
          out.append(
              pad(rounds == null ? "-" : signed(rounds.get(key - 1).difference()), PROGRESS_CELL));
        });
    Progress.METRICS.forEach(
        m -> {
          final Progress.Trend trend = seat.trend().get(m);
          out.append(pad(trend == null ? "-" : signed(trend.difference()), PROGRESS_CELL));
        });
    out.append(pad(seat.score() == null ? "-" : scoreDifference(seat.score()), SCORE))
        .append(seat.games())
        .append(" vs ")
        .append(seat.baselineGames())
        .append('\n');
  }

  private static String pooled(@Nullable final Progress.Pooled pooled) {
    return pooled == null ? "-" : signed(pooled.difference());
  }

  private static int seats(@Nullable final Progress.Pooled pooled) {
    return pooled == null ? 0 : pooled.seats();
  }

  static String signed(final Difference d) {
    if (d.mean() == null) {
      return "-";
    }
    final String base =
        String.format("%+.1f", d.mean()) + (d.ci() == null ? "" : String.format(" ±%.1f", d.ci()));
    return d.excludesZero() ? base + " *" : base;
  }

  static String render(final Scorecard card) {
    final StringBuilder out = new StringBuilder();
    out.append("Scorecard (cells: mean final gap ±95% CI; diff rows are against run 1;")
        .append(" * CI excludes 0, @t first turn it does;")
        .append(" score: win 1, loss 0, else ½)\n");
    runs(out, card);
    card.progress().forEach(p -> out.append('\n').append(progress(p, card)).append(roundRows(p)));
    for (final Box box : card.series()) {
      out.append('\n').append(box(box));
    }
    return out.toString();
  }

  private static void runs(final StringBuilder out, final Scorecard card) {
    for (int i = 0; i < card.runs().size(); i++) {
      final Scorecard.RunInfo run = card.runs().get(i);
      out.append(String.format("  run %d: %s, started %s%n", i + 1, run.label(), run.startedAt()));
    }
    card.warnings().forEach(w -> out.append("  WARNING: ").append(w).append('\n'));
  }

  private static String n(final Team team) {
    return "  n=" + team.games();
  }

  private static String box(final Box box) {
    final StringBuilder out = new StringBuilder();
    out.append(box.kata())
        .append(" · seat ")
        .append(box.seat())
        .append(" · reference ")
        .append(box.referenceAi())
        .append('\n');
    out.append(pad("", LABEL)).append(pad("games W-L-cap", RECORD)).append(pad("score", SCORE));
    box.metrics()
        .forEach(m -> out.append(pad(m.equals(box.primaryMetric()) ? m + " (primary)" : m, CELL)));
    out.append('\n');
    box.teams().forEach(team -> teamRow(out, team, box));
    box.teams().stream().skip(1).forEach(team -> differenceRow(out, team, box));
    out.append(pad("  seat / enemy", LABEL)).append('\n');
    box.teams().forEach(team -> absoluteRow(out, team, box));
    box.details().forEach(detail -> detail(out, detail, box));
    return out.toString();
  }

  private static void detail(final StringBuilder out, final StepDetail detail, final Box box) {
    out.append("\n  ")
        .append(detail.step())
        .append(" (seat-owned %, mean seat units; top ")
        .append(DETAIL_ROWS)
        .append(" by difference, full list in scorecard.json)\n");
    out.append("    ").append(pad("territory", LABEL));
    box.teams().forEach(team -> out.append(pad(team.label(), 34)));
    out.append('\n');
    detail.territories().stream()
        .limit(DETAIL_ROWS)
        .forEach(
            row -> {
              out.append("    ").append(pad(row.territory(), LABEL));
              row.tallies().forEach(tally -> out.append(pad(tally(tally), 34)));
              out.append('\n');
            });
  }

  static String tally(final Tally tally) {
    return String.format(
        "%3.0f%% %5.1f  n=%d", tally.seatOwned() * 100, tally.seatUnits(), tally.n());
  }

  private static void teamRow(final StringBuilder out, final Team team, final Box box) {
    out.append(pad(team.label(), LABEL))
        .append(pad(record(team), RECORD))
        .append(pad(score(team.score()), SCORE));
    box.metrics().forEach(m -> out.append(pad(summary(team.cells().get(m).gap()), CELL)));
    out.append('\n');
  }

  private static void differenceRow(final StringBuilder out, final Team team, final Box box) {
    out.append(pad("diff " + team.label(), LABEL))
        .append(pad("", RECORD))
        .append(pad(scoreDifference(team.scoreDifference()), SCORE));
    box.metrics()
        .forEach(
            m ->
                out.append(
                    pad(
                        difference(team.difference().get(m))
                            + separation(team.separatesAt().get(m)),
                        CELL)));
    out.append('\n');
  }

  private static void absoluteRow(final StringBuilder out, final Team team, final Box box) {
    out.append(pad("  " + team.label(), LABEL)).append(pad("", RECORD)).append(pad("", SCORE));
    box.metrics()
        .forEach(
            m -> {
              final Cell cell = team.cells().get(m);
              out.append(
                  pad(number(cell.seat().mean()) + " / " + number(cell.enemy().mean()), CELL));
            });
    out.append('\n');
  }

  static String record(final Team team) {
    final String base =
        team.games() + "  " + team.wins() + "-" + team.losses() + "-" + team.capped();
    final int failed = team.crashes() + team.timeouts();
    return failed == 0 ? base : base + " +" + failed + "!";
  }

  /** A score as a percentage. */
  static String score(final Summary s) {
    if (s.mean() == null) {
      return "-";
    }
    final String mean = String.format("%.0f%%", s.mean() * 100);
    return s.ci() == null ? mean : mean + String.format(" ±%.0f", s.ci() * 100);
  }

  static String scoreDifference(@Nullable final Difference d) {
    if (d == null || d.mean() == null) {
      return "";
    }
    final String base =
        d.ci() == null
            ? String.format("%+.0f", d.mean() * 100)
            : String.format("%+.0f ±%.0f", d.mean() * 100, d.ci() * 100);
    return d.excludesZero() ? base + " *" : base;
  }

  /** Where a difference first shows, eg: {@code " @t3"}. */
  static String separation(@Nullable final Integer turn) {
    return turn == null ? "" : " @t" + turn;
  }

  static String summary(final Summary s) {
    if (s.mean() == null) {
      return "-";
    }
    return s.ci() == null ? number(s.mean()) : number(s.mean()) + " ±" + number(s.ci());
  }

  static String difference(final Difference d) {
    if (d.mean() == null) {
      return "-";
    }
    final String base =
        d.ci() == null ? number(d.mean()) : number(d.mean()) + " ±" + number(d.ci());
    return d.excludesZero() ? base + " *" : base;
  }

  static String number(@Nullable final Double value) {
    return value == null ? "-" : String.format("%.1f", value);
  }

  private static String pad(final String text, final int width) {
    return text.length() >= width ? text + " " : text + " ".repeat(width - text.length());
  }
}
