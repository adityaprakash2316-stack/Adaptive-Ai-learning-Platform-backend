package com.smart.tutor.planning;

import com.smart.tutor.strategy.StrategyType;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Unit tests for {@link PlanningMetrics}.
 *
 * <p>Verifies live counters accumulate correctly across multiple recordings, that the average
 * confidence is computed correctly, that failures are tracked separately from successes, and
 * that a fresh instance starts at zero.
 */
class PlanningMetricsTest {

    @Test
    void freshInstanceSnapshotsAllZero() {
        PlanningMetrics metrics = new PlanningMetrics();

        PlanningMetrics.PlanningMetricsSnapshot snapshot = metrics.snapshot();

        assertThat(snapshot.totalPlansCreated()).isZero();
        assertThat(snapshot.totalPlanningFailures()).isZero();
        assertThat(snapshot.averageConfidenceOverall()).isZero();
        assertThat(snapshot.plansByStrategy()).isEmpty();
    }

    @Test
    void recordPlanCreatedAccumulatesCountAndAverageConfidence() {
        PlanningMetrics metrics = new PlanningMetrics();

        metrics.recordPlanCreated(StrategyType.VISUAL_LEARNING, 0.8);
        metrics.recordPlanCreated(StrategyType.VISUAL_LEARNING, 0.6);

        PlanningMetrics.PlanningMetricsSnapshot snapshot = metrics.snapshot();
        assertThat(snapshot.totalPlansCreated()).isEqualTo(2);
        assertThat(snapshot.averageConfidenceOverall()).isEqualTo(0.7);
        assertThat(snapshot.plansByStrategy()).containsEntry("VISUAL_LEARNING", 2L);
    }

    @Test
    void recordPlanCreatedTracksDistributionAcrossStrategies() {
        PlanningMetrics metrics = new PlanningMetrics();

        metrics.recordPlanCreated(StrategyType.VISUAL_LEARNING, 0.8);
        metrics.recordPlanCreated(StrategyType.CODE_FIRST, 0.9);

        PlanningMetrics.PlanningMetricsSnapshot snapshot = metrics.snapshot();
        assertThat(snapshot.plansByStrategy())
                .containsEntry("VISUAL_LEARNING", 1L)
                .containsEntry("CODE_FIRST", 1L);
    }

    @Test
    void recordPlanningFailureIsTrackedSeparatelyFromSuccesses() {
        PlanningMetrics metrics = new PlanningMetrics();

        metrics.recordPlanCreated(StrategyType.VISUAL_LEARNING, 0.8);
        metrics.recordPlanningFailure();
        metrics.recordPlanningFailure();

        PlanningMetrics.PlanningMetricsSnapshot snapshot = metrics.snapshot();
        assertThat(snapshot.totalPlansCreated()).isEqualTo(1);
        assertThat(snapshot.totalPlanningFailures()).isEqualTo(2);
    }
}
