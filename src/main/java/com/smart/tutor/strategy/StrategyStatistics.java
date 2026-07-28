package com.smart.tutor.strategy;
import java.util.Map;
/**
 * Strategy Statistics (Chapter 9D -- Strategy Selection Engine).
 *
 * The chapter brief's {@code GET /api/v1/strategy/statistics} payload --
 * deliberately distinct from {@link StrategyMetrics.StrategyMetricsSnapshot}:
 * {@code StrategyMetrics} answers "how is the live process performing
 * right now" (write-heavy atomic counters, reset on restart); {@code
 * StrategyStatistics} answers "what does the durable Strategy History
 * table say about outcomes so far" (aggregates computed from {@code
 * com.smart.tutor.model.StrategyHistory}, survives a restart). Pure
 * data holder, no behavior -- {@link StrategyHistoryService} is the
 * only place that computes one of these.
 */
public record StrategyStatistics(
        long totalSelections,
        Map<String, Long> selectedStrategyDistribution,
        double averageConfidenceOverall,
        double averageRankingScore,
        double averageRankingMargin
) {
    public static StrategyStatistics empty() {
        return new StrategyStatistics(0L, Map.of(), 0.0, 0.0, 0.0);
    }
}
