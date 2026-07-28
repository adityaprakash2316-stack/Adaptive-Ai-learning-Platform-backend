package com.smart.tutor.reasoning;

import java.util.Map;

/**
 * Reasoning Statistics (Chapter 9B -- AI Reasoning Engine, Half 2).
 *
 * The chapter brief's {@code GET /api/v1/reasoning/statistics} payload --
 * deliberately distinct from {@link ReasoningMetrics.ReasoningMetricsSnapshot}:
 * {@code ReasoningMetrics} answers "how is the live process performing
 * right now" (write-heavy atomic counters, reset on restart);
 * {@code ReasoningStatistics} answers "what does the durable Reasoning
 * History table say about outcomes so far" (aggregates computed from
 * {@link com.smart.tutor.model.ReasoningHistory}, survives a restart). Pure data holder, no
 * behavior -- {@link ReasoningHistoryService} is the only place that
 * computes one of these.
 */
public record ReasoningStatistics(
        long totalReasoningResults,
        Map<String, Long> learningStateDistribution,
        double averageLearningStability,
        double averageKnowledgeReadiness,
        double averageCognitiveReadiness,
        double averageConfidenceOverall
) {
    public static ReasoningStatistics empty() {
        return new ReasoningStatistics(0L, Map.of(), 0.0, 0.0, 0.0, 0.0);
    }
}
