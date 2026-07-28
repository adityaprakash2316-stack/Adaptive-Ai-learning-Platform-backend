package com.smart.tutor.decisioncontext.observability;

import com.smart.tutor.decisioncontext.DecisionContextMetrics;

import java.util.Map;

/**
 * Context Metrics Report (Chapter 9A production hardening -- Context
 * Observability).
 *
 * Everything {@link DecisionContextMetrics.MetricsSnapshot} already
 * reports (build/validation/rule timings, satisfied-rule count, average
 * confidence) plus the additional signals the chapter brief calls for:
 * Policy Evaluation Time, Cache Hit Ratio, Snapshot Creation Time,
 * Average Context Size, Health Score Distribution, and Context Failure
 * Count. Composition over modification -- {@code DecisionContextMetrics}
 * stays untouched (a completed, tested module); this wraps it.
 */
public record ContextMetricsReport(
        DecisionContextMetrics.MetricsSnapshot coreMetrics,
        double averagePolicyEvaluationTimeMillis,
        double cacheHitRatio,
        double averageSnapshotCreationTimeMillis,
        double averageContextSizeBytes,
        Map<String, Long> healthScoreDistribution,
        long contextFailureCount
) {
}
