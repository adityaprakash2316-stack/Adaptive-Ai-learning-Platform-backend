package com.smart.tutor.execution;

import java.util.Map;

/**
 * Execution Statistics (Chapter 9F -- Execution Plan Generator).
 *
 * <p>Durable aggregates over every {@code ExecutionHistory} row ever written -- survives a
 * restart, unlike {@link ExecutionMetrics}'s live counters. Mirrors {@code PlanningStatistics}'s
 * shape: total plans, average confidence, and a distribution -- here keyed by validation outcome
 * ({@code "VALID"} / {@code "INVALID"}) rather than by strategy, since this package deliberately
 * has no dependency on {@code StrategyType} (see the chapter brief's INPUT section). Includes
 * {@link #empty()}, the zero-value used when no execution plan has been generated yet, mirroring
 * {@code PlanningStatistics#empty()}.
 */
public record ExecutionStatistics(
        long totalPlans,
        double averageConfidenceOverall,
        double averageStageCoverage,
        Map<String, Long> validationDistribution) {

    public static ExecutionStatistics empty() {
        return new ExecutionStatistics(0, 0.0, 0.0, Map.of());
    }
}
