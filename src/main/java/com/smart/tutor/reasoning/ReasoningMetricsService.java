package com.smart.tutor.reasoning;

import org.springframework.stereotype.Service;

/**
 * Reasoning Metrics Service (Chapter 9B -- AI Reasoning Engine, Half 2).
 *
 * The Service Layer {@code ReasoningController}'s {@code /metrics} and
 * {@code /statistics} endpoints depend on -- matching this codebase's
 * "controllers never read a metrics component directly" convention
 * (see {@code DecisionContextController} -&gt; {@code DecisionContextMetrics},
 * where the metrics component itself doubles as the service since
 * Chapter 9A has no separate historical-statistics concept). Chapter 9B
 * splits the two questions {@link ReasoningMetrics} and {@link
 * ReasoningStatistics} each answer into their own read methods here
 * rather than merging them into one payload, since one is a live,
 * in-memory, restart-resetting counter set and the other is a durable
 * aggregate over {@link ReasoningHistoryService} -- collapsing them
 * would make it unclear to a caller which numbers survive a restart.
 */
@Service
public class ReasoningMetricsService {

    private final ReasoningMetrics metrics;
    private final ReasoningHistoryService historyService;

    public ReasoningMetricsService(ReasoningMetrics metrics, ReasoningHistoryService historyService) {
        this.metrics = metrics;
        this.historyService = historyService;
    }

    /** Live, in-process counters -- resets on restart. Backs {@code GET /api/v1/reasoning/metrics}. */
    public ReasoningMetrics.ReasoningMetricsSnapshot metrics() {
        return metrics.snapshot();
    }

    /** Durable aggregates over every Reasoning History row ever written -- survives a
     * restart. Backs {@code GET /api/v1/reasoning/statistics}. */
    public ReasoningStatistics statistics() {
        return historyService.statistics();
    }
}
