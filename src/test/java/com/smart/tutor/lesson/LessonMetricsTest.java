package com.smart.tutor.lesson;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Unit tests for {@link LessonMetrics} (Chapter 10C -- Lesson Delivery Engine, "Metrics Tests"
 * category from the chapter brief's TESTING section).
 *
 * <p>Verifies the live, in-process counters accumulate correctly and that {@link
 * LessonMetrics#snapshot()} computes {@code averageDeliveriesPerCompletedTrack} as {@code 0.0}
 * rather than dividing by zero when no lesson track has completed yet -- mirroring {@code
 * ConversationMetricsTest}'s coverage style from Chapter 10B.
 */
class LessonMetricsTest {

    @Test
    void snapshotStartsAtAllZeroes() {
        LessonMetrics metrics = new LessonMetrics();

        LessonMetrics.LessonMetricsSnapshot snapshot = metrics.snapshot();

        assertThat(snapshot.totalLessonsStarted()).isZero();
        assertThat(snapshot.totalLessonsDelivered()).isZero();
        assertThat(snapshot.totalLessonTracksCompleted()).isZero();
        assertThat(snapshot.averageDeliveriesPerCompletedTrack()).isEqualTo(0.0);
    }

    @Test
    void recordLessonStartedIncrementsCounter() {
        LessonMetrics metrics = new LessonMetrics();

        metrics.recordLessonStarted();
        metrics.recordLessonStarted();

        assertThat(metrics.snapshot().totalLessonsStarted()).isEqualTo(2);
    }

    @Test
    void recordLessonDeliveredIncrementsCounter() {
        LessonMetrics metrics = new LessonMetrics();

        metrics.recordLessonDelivered();
        metrics.recordLessonDelivered();
        metrics.recordLessonDelivered();

        assertThat(metrics.snapshot().totalLessonsDelivered()).isEqualTo(3);
    }

    @Test
    void recordLessonTrackCompletedAccumulatesAverageDeliveryCount() {
        LessonMetrics metrics = new LessonMetrics();

        metrics.recordLessonTrackCompleted(4);
        metrics.recordLessonTrackCompleted(6);

        LessonMetrics.LessonMetricsSnapshot snapshot = metrics.snapshot();
        assertThat(snapshot.totalLessonTracksCompleted()).isEqualTo(2);
        assertThat(snapshot.averageDeliveriesPerCompletedTrack()).isEqualTo(5.0);
    }
}
