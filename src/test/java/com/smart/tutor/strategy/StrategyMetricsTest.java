package com.smart.tutor.strategy;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Strategy Metrics tests (Chapter 9D).
 *
 * Verifies the atomic counters in {@link StrategyMetrics} accumulate
 * correctly and that {@link StrategyMetrics#snapshot()} derives its
 * averages/rates safely, including the empty-state (zero selections)
 * case where dividing by a sample count would otherwise be a
 * divide-by-zero. Mirrors {@code LearningDiagnosisMetricsTest}'s own
 * shape.
 */
class StrategyMetricsTest {

    @Test
    void snapshotOnFreshMetricsIsAllZero() {
        StrategyMetrics metrics = new StrategyMetrics();

        StrategyMetrics.StrategyMetricsSnapshot snapshot = metrics.snapshot();

        assertEquals(0L, snapshot.totalSelections());
        assertEquals(0.0, snapshot.averageSelectionTimeMillis());
        assertEquals(0L, snapshot.totalFailures());
        assertEquals(0.0, snapshot.averageConfidence());
        assertEquals(0.0, snapshot.reliableRate());
        assertTrue(snapshot.selectedStrategyDistribution().isEmpty());
    }

    @Test
    void recordSelectionAccumulatesCountsAndAverages() {
        StrategyMetrics metrics = new StrategyMetrics();

        metrics.recordSelection(1_000_000L, 0.8, true, "VISUAL_LEARNING");
        metrics.recordSelection(3_000_000L, 0.4, false, "CODE_FIRST");

        StrategyMetrics.StrategyMetricsSnapshot snapshot = metrics.snapshot();

        assertEquals(2L, snapshot.totalSelections());
        assertEquals(2.0, snapshot.averageSelectionTimeMillis(), 1e-6);
        assertEquals(0.6, snapshot.averageConfidence(), 1e-9);
        assertEquals(0.5, snapshot.reliableRate(), 1e-9);
        assertEquals(1L, snapshot.selectedStrategyDistribution().get("VISUAL_LEARNING"));
        assertEquals(1L, snapshot.selectedStrategyDistribution().get("CODE_FIRST"));
    }

    @Test
    void recordFailureIncrementsFailureCountIndependentlyOfSelectionCount() {
        StrategyMetrics metrics = new StrategyMetrics();

        metrics.recordFailure();
        metrics.recordFailure();
        metrics.recordSelection(1_000_000L, 0.9, true, "REVISION");

        StrategyMetrics.StrategyMetricsSnapshot snapshot = metrics.snapshot();

        assertEquals(2L, snapshot.totalFailures());
        assertEquals(1L, snapshot.totalSelections());
    }

    @Test
    void selectedStrategyDistributionAccumulatesRepeatedStrategiesTogether() {
        StrategyMetrics metrics = new StrategyMetrics();

        metrics.recordSelection(1_000_000L, 0.5, true, "THEORY_FIRST");
        metrics.recordSelection(1_000_000L, 0.5, true, "THEORY_FIRST");
        metrics.recordSelection(1_000_000L, 0.5, true, "PRACTICE_FIRST");

        StrategyMetrics.StrategyMetricsSnapshot snapshot = metrics.snapshot();

        assertEquals(2L, snapshot.selectedStrategyDistribution().get("THEORY_FIRST"));
        assertEquals(1L, snapshot.selectedStrategyDistribution().get("PRACTICE_FIRST"));
    }
}
