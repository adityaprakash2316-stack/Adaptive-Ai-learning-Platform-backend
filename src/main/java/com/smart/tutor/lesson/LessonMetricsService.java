package com.smart.tutor.lesson;

import org.springframework.stereotype.Service;

/**
 * Lesson Metrics Service (Chapter 10C -- Lesson Delivery Engine).
 *
 * <p>Facade over {@link LessonMetrics} (live) and {@link LessonHistoryService} (durable),
 * mirroring {@code ConversationMetricsService}'s role from Chapter 10B: {@link #metrics()}
 * answers "what's happened since this process started", {@link #statistics()} answers "what's
 * true across every lesson ever delivered". Delegates {@link #statistics()} to {@link
 * LessonHistoryService} rather than re-querying {@code LessonHistoryRepository} directly, so the
 * aggregate logic lives in exactly one place. Backs {@code GET /api/v1/lesson/metrics} and {@code
 * GET /api/v1/lesson/statistics}.
 */
@Service
public class LessonMetricsService {

    private final LessonMetrics metrics;
    private final LessonHistoryService historyService;

    public LessonMetricsService(LessonMetrics metrics, LessonHistoryService historyService) {
        this.metrics = metrics;
        this.historyService = historyService;
    }

    public LessonMetrics.LessonMetricsSnapshot metrics() {
        return metrics.snapshot();
    }

    public LessonStatistics statistics() {
        return historyService.statistics();
    }
}
