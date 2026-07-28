package com.smart.tutor.feedback;

import java.util.Map;

/**
 * Feedback Statistics (Chapter 10E -- Feedback &amp; Reflection Engine).
 *
 * <p>Durable aggregates over every {@code FeedbackHistory} row ever written -- survives a
 * restart, unlike {@link FeedbackMetrics}'s live counters. Mirrors {@code InteractionStatistics}'s
 * shape exactly from Chapter 10D: a total count, one or more averages, and a distribution --
 * here keyed by {@link FeedbackResult.FeedbackType} name rather than by {@code
 * InteractionEvaluation.CorrectnessLevel}, since this package's terminal signal is "what kind of
 * feedback did each session's latest generation produce", not "how did the last response come
 * out". {@link #averageFeedbackConfidence()} and {@link #averageSessionPerformance()} are
 * computed together from the same latest-per-session row set {@code
 * FeedbackHistoryService#statistics()} collapses down to, mirroring {@code
 * InteractionHistoryService#statistics()}'s own single-pass aggregation in Chapter 10D. Includes
 * {@link #empty()}, the zero-value used when no feedback has been generated yet, mirroring {@code
 * InteractionStatistics#empty()}.
 */
public record FeedbackStatistics(
        long totalFeedbackGenerated,
        double averageFeedbackConfidence,
        double averageSessionPerformance,
        Map<String, Long> feedbackTypeDistribution) {

    public static FeedbackStatistics empty() {
        return new FeedbackStatistics(0, 0.0, 0.0, Map.of());
    }
}
