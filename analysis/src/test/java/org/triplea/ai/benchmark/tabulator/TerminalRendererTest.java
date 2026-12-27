package org.triplea.ai.benchmark.tabulator;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.triplea.ai.benchmark.tabulator.Stats.Difference;
import org.triplea.ai.benchmark.tabulator.Stats.Summary;

class TerminalRendererTest {
  @Test
  void oneRunIsItsFinalGapPerSeatOnThePrimaryMetric() {
    final Scorecard card =
        new Scorecard(
            1,
            List.of(new Scorecard.RunInfo("a", "Hard Beta", "aaaaaaa111", "t0")),
            List.of(),
            List.of(),
            List.of(
                new Scorecard.Box(
                    "bw42v3-opener",
                    "Axis",
                    "Hard 16",
                    "tuv",
                    List.of("tuv", "income"),
                    List.of(team("Hard Beta @ aaaaaaa", 4, new Summary(4, 100.0, 10.0), null)),
                    List.of())));

    final List<String> lines = TerminalRenderer.summary(card).lines().toList();

    assertThat(lines.get(lines.size() - 1))
        .startsWith("bw42v3-opener")
        .contains("Axis", "tuv", "100.0 ±10.0  n=4")
        .doesNotContain("income");
  }

  private static Scorecard.Team team(
      final String label, final int games, final Summary gap, final Difference difference) {
    final Summary none = new Summary(games, null, null);
    return new Scorecard.Team(
        label,
        games,
        0,
        0,
        0,
        0,
        0,
        none,
        null,
        Map.of("tuv", new Scorecard.Cell(gap, none, none)),
        difference == null ? Map.of() : Map.of("tuv", difference),
        Map.of(),
        Map.of());
  }
}
