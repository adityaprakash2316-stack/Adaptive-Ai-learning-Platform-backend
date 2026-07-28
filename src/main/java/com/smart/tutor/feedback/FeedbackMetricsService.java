package com.smart.tutor.feedback;

import org.springframework.stereotype.Service;

/**
 * Feedback Metrics Service (Chapter 10E -- Feedback &amp; Reflection Engine).
 *
 * <p>Facade over {@link FeedbackMetrics} (live) and {@link FeedbackHistoryService} (durable),
 * mirroring {@code InteractionMetricsService}'s role from Chapter 10D: {@link #metrics()} answers
 * "what's happened since this process started", {@link #statistics()} answers "what's true
 * across every feedback generation ever recorded". Delegates {@link #statistics()} to {@link
 * FeedbackHistoryService} rather than re-querying {@code FeedbackHistoryRepository} directly, so
 * the aggregate logic lives in exactly one place. Backs {@code GET /api/v1/feedback/metrics} and
 * {@code GET /api/v1/feedback/statistics}.
 */
@Service
public class FeedbackMetricsService {

    private final FeedbackMetrics metrics;
    private final FeedbackHistoryService historyService;

    public FeedbackMetricsService(FeedbackMetrics metrics, FeedbackHistoryService historyService) {
        this.metrics = metrics;
        this.historyService = historyService;
    }

    public FeedbackMetrics.FeedbackMetricsSnapshot metrics() {
        return metrics.snapshot();
    }

    public FeedbackStatistics statistics() {
        return historyService.statistics();
    }
}
