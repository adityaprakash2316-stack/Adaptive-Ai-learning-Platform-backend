package com.smart.tutor.reasoning;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Reasoning Metrics tests (Chapter 9B).
 *
 * Verifies the atomic counters in {@link ReasoningMetrics} accumulate
 * correctly and that {@link ReasoningMetrics#snapshot()} derives its
 * averages/rates safely, including the empty-state (zero analyses)
 * case where dividing by a sample count would otherwise be a
 * divide-by-zero.
 */
class ReasoningMetricsTest {

    @Test
    void snapshotOnFreshMetricsIsAllZero() {
        ReasoningMetrics metrics = new ReasoningMetrics();

        ReasoningMetrics.ReasoningMetricsSnapshot snapshot = metrics.snapshot();

        assertEquals(0L, snapshot.totalAnalyses());
        assertEquals(0.0, snapshot.averageAnalysisTimeMillis());
        assertEquals(0L, snapshot.totalFailures());
        assertEquals(0.0, snapshot.averageConfidence());
        assertEquals(0.0, snapshot.reliableRate());
        assertTrue(snapshot.learningStateDistribution().isEmpty());
    }

    @Test
    void recordAnalysisAccumulatesCountsAndAverages() {
        ReasoningMetrics metrics = new ReasoningMetrics();

        metrics.recordAnalysis(1_000_000L, 0.8, true, "STABLE");
        metrics.recordAnalysis(3_000_000L, 0.4, false, "DECLINING");

        ReasoningMetrics.ReasoningMetricsSnapshot snapshot = metrics.snapshot();

        assertEquals(2L, snapshot.totalAnalyses());
        assertEquals(2.0, snapshot.averageAnalysisTimeMillis(), 1e-6);
        assertEquals(0.6, snapshot.averageConfidence(), 1e-9);
        assertEquals(0.5, snapshot.reliableRate(), 1e-9);
        assertEquals(1L, snapshot.learningStateDistribution().get("STABLE"));
        assertEquals(1L, snapshot.learningStateDistribution().get("DECLINING"));
    }

    @Test
    void recordFailureIncrementsFailureCountIndependentlyOfAnalysisCount() {
        ReasoningMetrics metrics = new ReasoningMetrics();

        metrics.recordFailure();
        metrics.recordFailure();
        metrics.recordAnalysis(1_000_000L, 0.9, true, "IMPROVING");

        ReasoningMetrics.ReasoningMetricsSnapshot snapshot = metrics.snapshot();

        assertEquals(2L, snapshot.totalFailures());
        assertEquals(1L, snapshot.totalAnalyses());
    }

    @Test
    void learningStateDistributionAccumulatesRepeatedStatesTogether() {
        ReasoningMetrics metrics = new ReasoningMetrics();

        metrics.recordAnalysis(1_000_000L, 0.5, true, "STABLE");
        metrics.recordAnalysis(1_000_000L, 0.5, true, "STABLE");
        metrics.recordAnalysis(1_000_000L, 0.5, true, "STRUGGLING");

        ReasoningMetrics.ReasoningMetricsSnapshot snapshot = metrics.snapshot();

        assertEquals(2L, snapshot.learningStateDistribution().get("STABLE"));
        assertEquals(1L, snapshot.learningStateDistribution().get("STRUGGLING"));
    }
}
