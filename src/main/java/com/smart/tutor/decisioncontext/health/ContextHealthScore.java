package com.smart.tutor.decisioncontext.health;

/**
 * Context Health Score (Chapter 9A production hardening -- Context
 * Health Engine).
 *
 * Overall Health Score plus the four component scores the chapter brief
 * asks for (Completeness, Integrity, Freshness, Reliability), each on a
 * 0.0-1.0 scale. {@code overall} is a weighted average -- see {@link
 * ContextHealthService} for the weights and the reasoning behind them --
 * rather than a plain mean, so a single missing critical field can't be
 * diluted into an artificially healthy-looking overall number.
 */
public record ContextHealthScore(double overall, double completeness, double integrity,
                                  double freshness, double reliability) {

    public static final double HEALTHY_THRESHOLD = 0.6;

    public boolean isHealthy() {
        return overall >= HEALTHY_THRESHOLD;
    }
}
