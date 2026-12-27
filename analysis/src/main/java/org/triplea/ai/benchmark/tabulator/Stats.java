package org.triplea.ai.benchmark.tabulator;

import java.util.Collection;
import javax.annotation.Nullable;
import org.apache.commons.math3.distribution.TDistribution;

/** Means with two-sided 95% Student-t confidence intervals. */
final class Stats {
  private Stats() {}

  /**
   * A sample's size, mean, and CI half-width. {@code mean} is null for an empty sample and {@code
   * ci} is null below two values.
   */
  record Summary(int n, @Nullable Double mean, @Nullable Double ci) {}

  /**
   * A difference of two means with its Welch CI half-width and degrees of freedom. {@code ci} is
   * null when the samples can't say how far off it is: one has fewer than two values, or neither
   * varies yet they differ.
   */
  record Difference(@Nullable Double mean, @Nullable Double ci, @Nullable Double df) {
    Difference(@Nullable final Double mean, @Nullable final Double ci) {
      this(mean, ci, null);
    }

    boolean excludesZero() {
      return mean != null && ci != null && Math.abs(mean) > ci;
    }

    Difference times(final double factor) {
      return new Difference(
          mean == null ? null : mean * factor, ci == null ? null : ci * Math.abs(factor), df);
    }
  }

  static Summary summarize(final Collection<Double> values) {
    final int n = values.size();
    if (n == 0) {
      return new Summary(0, null, null);
    }
    final double mean = mean(values);
    if (n == 1) {
      return new Summary(1, mean, null);
    }
    return new Summary(n, mean, tCritical(n - 1) * Math.sqrt(variance(values, mean) / n));
  }

  /** {@code b} minus {@code a}. */
  static Difference difference(final Collection<Double> a, final Collection<Double> b) {
    if (a.isEmpty() || b.isEmpty()) {
      return new Difference(null, null);
    }
    final double diff = mean(b) - mean(a);
    if (a.size() < 2 || b.size() < 2) {
      return new Difference(diff, null);
    }
    final double va = variance(a, mean(a)) / a.size();
    final double vb = variance(b, mean(b)) / b.size();
    final double se = Math.sqrt(va + vb);
    if (se == 0) {
      return new Difference(diff, diff == 0 ? 0.0 : null);
    }
    final double df = (va + vb) * (va + vb) / (va * va / (a.size() - 1) + vb * vb / (b.size() - 1));
    return new Difference(diff, tCritical(df) * se, df);
  }

  /**
   * The mean of independent differences that all have a CI, each weighing the same. The standard
   * errors combine, with Welch-Satterthwaite degrees of freedom; combining the half-widths would
   * count each one's small-sample margin again and hide real effects.
   */
  static Difference meanOf(final Collection<Difference> differences) {
    final int n = differences.size();
    final double mean = differences.stream().mapToDouble(Difference::mean).sum() / n;
    double variance = 0;
    double perDegree = 0;
    for (final Difference d : differences) {
      if (d.df() != null) {
        final double v = Math.pow(d.ci() / tCritical(d.df()), 2);
        variance += v;
        perDegree += v * v / d.df();
      }
    }
    if (variance == 0) {
      return new Difference(mean, 0.0);
    }
    final double df = variance * variance / perDegree;
    return new Difference(mean, tCritical(df) * Math.sqrt(variance) / n, df);
  }

  private static double tCritical(final double degreesOfFreedom) {
    return new TDistribution(degreesOfFreedom).inverseCumulativeProbability(0.975);
  }

  private static double mean(final Collection<Double> values) {
    return values.stream().mapToDouble(Double::doubleValue).average().orElseThrow();
  }

  private static double variance(final Collection<Double> values, final double mean) {
    return values.stream().mapToDouble(v -> (v - mean) * (v - mean)).sum() / (values.size() - 1);
  }
}
