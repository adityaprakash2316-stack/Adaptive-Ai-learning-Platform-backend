package com.smart.tutor.planning;

import java.util.Map;

/**
 * Planning Statistics (Chapter 9E -- Execution Planning Engine).
 *
 * <p>Durable aggregates over every {@code PlanningHistory} row ever written -- survives a
 * restart, unlike {@link PlanningMetrics}'s live counters. Mirrors {@code StrategyStatistics}'s
 * shape exactly, including the {@link #empty()} zero-value used when no blueprint has been
 * created yet (see {@code StrategyHistoryServiceTest#statisticsReturnsEmptyWhenNoHistoryStored}).
 */
public record PlanningStatistics(
        long totalPlans,
        double averageConfidenceOverall,
        double averageSequenceCompleteness,
        Map<String, Long> selectedStrategyDistribution) {

    public static PlanningStatistics empty() {
        return new PlanningStatistics(0, 0.0, 0.0, Map.of());
    }
}
