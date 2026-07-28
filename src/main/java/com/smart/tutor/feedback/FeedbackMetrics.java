package com.smart.tutor.feedback;

import org.springframework.stereotype.Component;

import java.util.concurrent.atomic.DoubleAdder;
import java.util.concurrent.atomic.LongAdder;

/**
 * Feedback Metrics (Chapter 10E -- Feedback &amp; Reflection Engine).
 *
 * <p>Live, in-process counters -- reset on restart, distinct from the durable {@link
 * FeedbackStatistics} {@link FeedbackHistoryService} computes from stored rows. Mirrors {@code
 * InteractionMetrics}'s role exactly from Chapter 10D. Thread-safe via {@link LongAdder}/{@link
 * DoubleAdder}, since feedback generation across many students runs concurrently. Backs {@code
 * GET /api/v1/feedback/metrics}.
 *
 * <p>{@code InteractionMetrics} tracks all four {@code CorrectnessLevel} values individually
 * since that enum only has four members; {@link FeedbackResult.FeedbackType} has eleven, so this
 * class tracks individual counters only for the types the chapter brief's OUTPUT and STORE
 * sections call out by name for reporting purposes (correct / incorrect / partial / confidence /
 * achievement-recognition / session-summary feedback), keeping the remaining, rarer types folded
 * into {@link #totalFeedbackGenerated}. This is this class's own documented default, flagged for
 * widening if a future consumer needs a per-type breakdown of the full eleven-value enum.
 */
@Component
public class FeedbackMetrics {

    private final LongAdder totalFeedbackGenerated = new LongAdder();
    private final LongAdder totalCorrectAnswerFeedback = new LongAdder();
    private final LongAdder totalIncorrectAnswerFeedback = new LongAdder();
    private final LongAdder totalPartialUnderstandingFeedback = new LongAdder();
    private final LongAdder totalConfidenceFeedback = new LongAdder();
    private final LongAdder totalAchievementRecognition = new LongAdder();
    private final LongAdder totalSessionSummary = new LongAdder();
    private final LongAdder totalReliableConfidence = new LongAdder();
    private final DoubleAdder feedbackConfidenceSum = new DoubleAdder();
    private final DoubleAdder sessionPerformanceSum = new DoubleAdder();
    private final LongAdder totalFeedbackTracksCompleted = new LongAdder();

    /** Records one completed {@code FeedbackEngine#generate} pass. {@code reliable} is {@link
     * FeedbackConfidence#isReliable()} on the resulting {@link FeedbackResult#feedbackConfidence()}. */
    public void recordFeedbackGenerated(FeedbackResult.FeedbackType type, double confidenceOverall,
                                         double sessionPerformance, boolean reliable) {
        totalFeedbackGenerated.increment();
        feedbackConfidenceSum.add(confidenceOverall);
        sessionPerformanceSum.add(sessionPerformance);
        if (reliable) {
            totalReliableConfidence.increment();
        }
        switch (type) {
            case CORRECT_ANSWER_FEEDBACK -> totalCorrectAnswerFeedback.increment();
            case INCORRECT_ANSWER_FEEDBACK -> totalIncorrectAnswerFeedback.increment();
            case PARTIAL_UNDERSTANDING_FEEDBACK -> totalPartialUnderstandingFeedback.increment();
            case CONFIDENCE_FEEDBACK -> totalConfidenceFeedback.increment();
            case ACHIEVEMENT_RECOGNITION -> totalAchievementRecognition.increment();
            case SESSION_SUMMARY -> totalSessionSummary.increment();
            default -> {
                // ENCOURAGEMENT, MOTIVATION, LEARNING_TIP, REVISION_SUGGESTION, and
                // NEXT_STEP_RECOMMENDATION are folded into totalFeedbackGenerated only -- see
                // class-level docs.
            }
        }
    }

    /** Records that a session's feedback track has reached its final generation (lesson progress
     * at 100%, i.e. a {@code SESSION_SUMMARY}-typed feedback was produced). */
    public void recordFeedbackTrackCompleted() {
        totalFeedbackTracksCompleted.increment();
    }

    public FeedbackMetricsSnapshot snapshot() {
        long generated = totalFeedbackGenerated.sum();
        double averageConfidence = generated == 0 ? 0.0 : feedbackConfidenceSum.sum() / generated;
        double averageSessionPerformance = generated == 0 ? 0.0 : sessionPerformanceSum.sum() / generated;
        double reliableRate = generated == 0 ? 0.0 : (double) totalReliableConfidence.sum() / generated;
        return new FeedbackMetricsSnapshot(
                generated,
                totalCorrectAnswerFeedback.sum(),
                totalIncorrectAnswerFeedback.sum(),
                totalPartialUnderstandingFeedback.sum(),
                totalConfidenceFeedback.sum(),
                totalAchievementRecognition.sum(),
                totalSessionSummary.sum(),
                totalFeedbackTracksCompleted.sum(),
                averageConfidence,
                averageSessionPerformance,
                reliableRate);
    }

    public record FeedbackMetricsSnapshot(
            long totalFeedbackGenerated,
            long totalCorrectAnswerFeedback,
            long totalIncorrectAnswerFeedback,
            long totalPartialUnderstandingFeedback,
            long totalConfidenceFeedback,
            long totalAchievementRecognition,
            long totalSessionSummary,
            long totalFeedbackTracksCompleted,
            double averageFeedbackConfidence,
            double averageSessionPerformance,
            double reliableConfidenceRate) {
    }
}
