package com.smart.tutor.execution;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Unit tests for {@link ExecutionMetrics}.
 *
 * <p>Verifies live counters accumulate correctly across multiple recordings, that the average
 * confidence is computed correctly, that valid and invalid plans are tallied separately, that
 * failures are tracked separately from successes, and that a fresh instance starts at zero --
 * mirroring {@code PlanningMetricsTest} in Chapter 9E.
 */
class ExecutionMetricsTest {

    @Test
    void freshInstanceSnapshotsAllZero() {
        ExecutionMetrics metrics = new ExecutionMetrics();

        ExecutionMetrics.ExecutionMetricsSnapshot snapshot = metrics.snapshot();

        assertThat(snapshot.totalPlansGenerated()).isZero();
        assertThat(snapshot.totalGenerationFailures()).isZero();
        assertThat(snapshot.averageConfidenceOverall()).isZero();
        assertThat(snapshot.validPlanCount()).isZero();
        assertThat(snapshot.invalidPlanCount()).isZero();
    }

    @Test
    void recordPlanGeneratedAccumulatesCountAndAverageConfidence() {
        ExecutionMetrics metrics = new ExecutionMetrics();

        metrics.recordPlanGenerated(true, 0.8);
        metrics.recordPlanGenerated(true, 0.6);

        ExecutionMetrics.ExecutionMetricsSnapshot snapshot = metrics.snapshot();

        assertThat(snapshot.totalPlansGenerated()).isEqualTo(2);
        assertThat(snapshot.averageConfidenceOverall()).isEqualTo(0.7);
    }

    @Test
    void recordPlanGeneratedTracksValidAndInvalidCountsSeparately() {
        ExecutionMetrics metrics = new ExecutionMetrics();

        metrics.recordPlanGenerated(true, 0.9);
        metrics.recordPlanGenerated(true, 0.9);
        metrics.recordPlanGenerated(false, 0.3);

        ExecutionMetrics.ExecutionMetricsSnapshot snapshot = metrics.snapshot();

        assertThat(snapshot.validPlanCount()).isEqualTo(2);
        assertThat(snapshot.invalidPlanCount()).isEqualTo(1);
    }

    @Test
    void recordGenerationFailureIsTrackedSeparatelyFromSuccesses() {
        ExecutionMetrics metrics = new ExecutionMetrics();

        metrics.recordPlanGenerated(true, 0.8);
        metrics.recordGenerationFailure();
        metrics.recordGenerationFailure();

        ExecutionMetrics.ExecutionMetricsSnapshot snapshot = metrics.snapshot();

        assertThat(snapshot.totalPlansGenerated()).isEqualTo(1);
        assertThat(snapshot.totalGenerationFailures()).isEqualTo(2);
    }
}
