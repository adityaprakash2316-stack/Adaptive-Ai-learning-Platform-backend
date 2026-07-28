package com.smart.tutor.interaction;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Unit tests for {@link InteractionMetrics} (Chapter 10D -- Student Interaction Engine, "Metrics
 * Tests" category from the chapter brief's TESTING section).
 *
 * <p>Verifies the live, in-process counters accumulate correctly and that {@link
 * InteractionMetrics#snapshot()} computes {@code averageInteractionScore} and {@code
 * correctRate} as {@code 0.0} rather than dividing by zero when no interaction has been evaluated
 * yet -- mirroring {@code LessonMetricsTest}'s coverage style from Chapter 10C.
 */
class InteractionMetricsTest {

    @Test
    void snapshotStartsAtAllZeroes() {
        InteractionMetrics metrics = new InteractionMetrics();

        InteractionMetrics.InteractionMetricsSnapshot snapshot = metrics.snapshot();

        assertThat(snapshot.totalInteractionsStarted()).isZero();
        assertThat(snapshot.totalInteractionsEvaluated()).isZero();
        assertThat(snapshot.totalCorrect()).isZero();
        assertThat(snapshot.totalIncorrect()).isZero();
        assertThat(snapshot.totalPartial()).isZero();
        assertThat(snapshot.totalSkipped()).isZero();
        assertThat(snapshot.totalInteractionTracksCompleted()).isZero();
        assertThat(snapshot.averageInteractionScore()).isEqualTo(0.0);
        assertThat(snapshot.correctRate()).isEqualTo(0.0);
    }

    @Test
    void recordInteractionStartedIncrementsCounter() {
        InteractionMetrics metrics = new InteractionMetrics();

        metrics.recordInteractionStarted();
        metrics.recordInteractionStarted();

        assertThat(metrics.snapshot().totalInteractionsStarted()).isEqualTo(2);
    }

    @Test
    void recordInteractionEvaluatedIncrementsCorrectnessBucketsAndScoreSum() {
        InteractionMetrics metrics = new InteractionMetrics();

        metrics.recordInteractionEvaluated(InteractionEvaluation.CorrectnessLevel.CORRECT, 0.9);
        metrics.recordInteractionEvaluated(InteractionEvaluation.CorrectnessLevel.INCORRECT, 0.1);
        metrics.recordInteractionEvaluated(InteractionEvaluation.CorrectnessLevel.PARTIAL, 0.5);
        metrics.recordInteractionEvaluated(InteractionEvaluation.CorrectnessLevel.SKIPPED, 0.0);

        InteractionMetrics.InteractionMetricsSnapshot snapshot = metrics.snapshot();

        assertThat(snapshot.totalInteractionsEvaluated()).isEqualTo(4);
        assertThat(snapshot.totalCorrect()).isEqualTo(1);
        assertThat(snapshot.totalIncorrect()).isEqualTo(1);
        assertThat(snapshot.totalPartial()).isEqualTo(1);
        assertThat(snapshot.totalSkipped()).isEqualTo(1);
        assertThat(snapshot.averageInteractionScore()).isEqualTo(0.375);
        assertThat(snapshot.correctRate()).isEqualTo(0.25);
    }

    @Test
    void recordInteractionTrackCompletedIncrementsCounter() {
        InteractionMetrics metrics = new InteractionMetrics();

        metrics.recordInteractionTrackCompleted();
        metrics.recordInteractionTrackCompleted();
        metrics.recordInteractionTrackCompleted();

        assertThat(metrics.snapshot().totalInteractionTracksCompleted()).isEqualTo(3);
    }
}
