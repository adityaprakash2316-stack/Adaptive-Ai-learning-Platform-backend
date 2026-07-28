package com.smart.tutor.adaptive;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Unit tests for {@link TutorMetrics}.
 *
 * <p>Verifies each {@code recordX} method increments exactly its own counter, that {@link
 * TutorMetrics#recordSessionEnded(boolean, double)} routes to the completed or cancelled counter
 * based on its {@code boolean} argument, and that {@link TutorMetrics#snapshot()}'s average
 * completion percentage is {@code 0.0} before any session has ended rather than {@code NaN} --
 * mirroring {@code ExecutionMetricsTest}'s equivalent coverage in Chapter 9F.
 */
class TutorMetricsTest {

    private TutorMetrics metrics;

    @BeforeEach
    void setUp() {
        metrics = new TutorMetrics();
    }

    @Test
    void snapshotStartsAtAllZeros() {
        TutorMetrics.TutorMetricsSnapshot snapshot = metrics.snapshot();

        assertThat(snapshot.totalSessionsStarted()).isZero();
        assertThat(snapshot.totalSessionsCompleted()).isZero();
        assertThat(snapshot.totalSessionsCancelled()).isZero();
        assertThat(snapshot.totalSessionsPaused()).isZero();
        assertThat(snapshot.averageCompletionPercentage()).isEqualTo(0.0);
    }

    @Test
    void recordSessionStartedIncrementsOnlyStartedCounter() {
        metrics.recordSessionStarted();
        metrics.recordSessionStarted();

        TutorMetrics.TutorMetricsSnapshot snapshot = metrics.snapshot();

        assertThat(snapshot.totalSessionsStarted()).isEqualTo(2);
        assertThat(snapshot.totalSessionsCompleted()).isZero();
    }

    @Test
    void recordSessionPausedIncrementsOnlyPausedCounter() {
        metrics.recordSessionPaused();

        assertThat(metrics.snapshot().totalSessionsPaused()).isEqualTo(1);
    }

    @Test
    void recordSessionEndedWithCompletedTrueIncrementsCompletedCounter() {
        metrics.recordSessionEnded(true, 100.0);

        TutorMetrics.TutorMetricsSnapshot snapshot = metrics.snapshot();

        assertThat(snapshot.totalSessionsCompleted()).isEqualTo(1);
        assertThat(snapshot.totalSessionsCancelled()).isZero();
        assertThat(snapshot.averageCompletionPercentage()).isEqualTo(100.0);
    }

    @Test
    void recordSessionEndedWithCompletedFalseIncrementsCancelledCounter() {
        metrics.recordSessionEnded(false, 40.0);

        TutorMetrics.TutorMetricsSnapshot snapshot = metrics.snapshot();

        assertThat(snapshot.totalSessionsCancelled()).isEqualTo(1);
        assertThat(snapshot.totalSessionsCompleted()).isZero();
    }

    @Test
    void snapshotAveragesCompletionPercentageAcrossEndedSessions() {
        metrics.recordSessionEnded(true, 100.0);
        metrics.recordSessionEnded(false, 50.0);

        assertThat(metrics.snapshot().averageCompletionPercentage()).isEqualTo(75.0);
    }
}
