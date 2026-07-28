package com.smart.tutor.strategy;
import org.springframework.stereotype.Service;
/**
 * Strategy Metrics Service (Chapter 9D -- Strategy Selection Engine).
 *
 * The Service Layer {@code StrategyController}'s {@code /metrics} and
 * {@code /statistics} endpoints depend on -- matching this codebase's
 * "controllers never read a metrics component directly" convention
 * (see {@code LearningDiagnosisMetricsService} in Chapter 9C). Splits
 * the two questions {@link StrategyMetrics} and {@link
 * StrategyStatistics} each answer into their own read methods here
 * rather than merging them into one payload, since one is a live,
 * in-memory, restart-resetting counter set and the other is a durable
 * aggregate over {@link StrategyHistoryService} -- collapsing them
 * would make it unclear to a caller which numbers survive a restart.
 */
@Service
public class StrategyMetricsService {
    private final StrategyMetrics metrics;
    private final StrategyHistoryService historyService;
    public StrategyMetricsService(StrategyMetrics metrics, StrategyHistoryService historyService) {
        this.metrics = metrics;
        this.historyService = historyService;
    }
    /** Live, in-process counters -- resets on restart. Backs {@code GET /api/v1/strategy/metrics}. */
    public StrategyMetrics.StrategyMetricsSnapshot metrics() {
        return metrics.snapshot();
    }
    /** Durable aggregates over every Strategy History row ever written -- survives a restart.
     * Backs {@code GET /api/v1/strategy/statistics}. */
    public StrategyStatistics statistics() {
        return historyService.statistics();
    }
}
