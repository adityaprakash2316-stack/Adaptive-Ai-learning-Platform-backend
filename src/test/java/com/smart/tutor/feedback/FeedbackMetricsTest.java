package com.smart.tutor.feedback;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Unit tests for {@link FeedbackMetrics} (Chapter 10E -- Feedback &amp; Reflection Engine,
 * "Metrics Tests" category from the chapter brief's TESTING section).
 *
 * <p>Verifies the live, in-process counters accumulate correctly and that {@link
 * FeedbackMetrics#snapshot()} computes its three averages as {@code 0.0} rather than dividing by
 * zero when no feedback has been generated yet -- mirroring {@code InteractionMetricsTest}'s
 * coverage style from Chapter 10D.
 */
class FeedbackMetricsTest {

    @Test
    void snapshotStartsAtAllZeroes() {
        FeedbackMetrics metrics = new FeedbackMetrics();

        FeedbackMetrics.FeedbackMetricsSnapshot snapshot = metrics.snapshot();

        assertThat(snapshot.totalFeedbackGenerated()).isZero();
        assertThat(snapshot.totalCorrectAnswerFeedback()).isZero();
        assertThat(snapshot.totalIncorrectAnswerFeedback()).isZero();
        assertThat(snapshot.totalPartialUnderstandingFeedback()).isZero();
        assertThat(snapshot.totalConfidenceFeedback()).isZero();
        assertThat(snapshot.totalAchievementRecognition()).isZero();
        assertThat(snapshot.totalSessionSummary()).isZero();
        assertThat(snapshot.totalFeedbackTracksCompleted()).isZero();
        assertThat(snapshot.averageFeedbackConfidence()).isEqualTo(0.0);
        assertThat(snapshot.averageSessionPerformance()).isEqualTo(0.0);
        assertThat(snapshot.reliableConfidenceRate()).isEqualTo(0.0);
    }

    @Test
    void recordFeedbackGeneratedIncrementsTypeBucketsAndSums() {
        FeedbackMetrics metrics = new FeedbackMetrics();

        metrics.recordFeedbackGenerated(FeedbackResult.FeedbackType.CORRECT_ANSWER_FEEDBACK, 0.9, 0.8, true);
        metrics.recordFeedbackGenerated(FeedbackResult.FeedbackType.INCORRECT_ANSWER_FEEDBACK, 0.5, 0.3, false);
        metrics.recordFeedbackGenerated(FeedbackResult.FeedbackType.PARTIAL_UNDERSTANDING_FEEDBACK, 0.6, 0.5, true);
        metrics.recordFeedbackGenerated(FeedbackResult.FeedbackType.CONFIDENCE_FEEDBACK, 0.4, 0.2, false);

        FeedbackMetrics.FeedbackMetricsSnapshot snapshot = metrics.snapshot();

        assertThat(snapshot.totalFeedbackGenerated()).isEqualTo(4);
        assertThat(snapshot.totalCorrectAnswerFeedback()).isEqualTo(1);
        assertThat(snapshot.totalIncorrectAnswerFeedback()).isEqualTo(1);
        assertThat(snapshot.totalPartialUnderstandingFeedback()).isEqualTo(1);
        assertThat(snapshot.totalConfidenceFeedback()).isEqualTo(1);
        assertThat(snapshot.averageFeedbackConfidence()).isEqualTo(0.6);
        assertThat(snapshot.averageSessionPerformance()).isEqualTo(0.45);
        assertThat(snapshot.reliableConfidenceRate()).isEqualTo(0.5);
    }

    @Test
    void achievementRecognitionAndSessionSummaryAreCountedSeparately() {
        FeedbackMetrics metrics = new FeedbackMetrics();

        metrics.recordFeedbackGenerated(FeedbackResult.FeedbackType.ACHIEVEMENT_RECOGNITION, 0.9, 0.9, true);
        metrics.recordFeedbackGenerated(FeedbackResult.FeedbackType.SESSION_SUMMARY, 0.9, 0.9, true);

        FeedbackMetrics.FeedbackMetricsSnapshot snapshot = metrics.snapshot();

        assertThat(snapshot.totalAchievementRecognition()).isEqualTo(1);
        assertThat(snapshot.totalSessionSummary()).isEqualTo(1);
    }

    @Test
    void otherFeedbackTypesAreCountedOnlyInTotal() {
        FeedbackMetrics metrics = new FeedbackMetrics();

        metrics.recordFeedbackGenerated(FeedbackResult.FeedbackType.ENCOURAGEMENT, 0.7, 0.7, true);
        metrics.recordFeedbackGenerated(FeedbackResult.FeedbackType.MOTIVATION, 0.7, 0.7, true);
        metrics.recordFeedbackGenerated(FeedbackResult.FeedbackType.LEARNING_TIP, 0.7, 0.7, true);
        metrics.recordFeedbackGenerated(FeedbackResult.FeedbackType.REVISION_SUGGESTION, 0.7, 0.7, true);
        metrics.recordFeedbackGenerated(FeedbackResult.FeedbackType.NEXT_STEP_RECOMMENDATION, 0.7, 0.7, true);

        FeedbackMetrics.FeedbackMetricsSnapshot snapshot = metrics.snapshot();

        assertThat(snapshot.totalFeedbackGenerated()).isEqualTo(5);
        assertThat(snapshot.totalCorrectAnswerFeedback()).isZero();
        assertThat(snapshot.totalIncorrectAnswerFeedback()).isZero();
        assertThat(snapshot.totalPartialUnderstandingFeedback()).isZero();
        assertThat(snapshot.totalConfidenceFeedback()).isZero();
        assertThat(snapshot.totalAchievementRecognition()).isZero();
        assertThat(snapshot.totalSessionSummary()).isZero();
    }

    @Test
    void recordFeedbackTrackCompletedIncrementsCounter() {
        FeedbackMetrics metrics = new FeedbackMetrics();

        metrics.recordFeedbackTrackCompleted();
        metrics.recordFeedbackTrackCompleted();

        assertThat(metrics.snapshot().totalFeedbackTracksCompleted()).isEqualTo(2);
    }
}
