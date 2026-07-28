package com.smart.tutor.interaction;

import org.springframework.stereotype.Service;

/**
 * Interaction Metrics Service (Chapter 10D -- Student Interaction Engine).
 *
 * <p>Facade over {@link InteractionMetrics} (live) and {@link InteractionHistoryService}
 * (durable), mirroring {@code LessonMetricsService}'s role from Chapter 10C: {@link #metrics()}
 * answers "what's happened since this process started", {@link #statistics()} answers "what's
 * true across every interaction ever evaluated". Delegates {@link #statistics()} to {@link
 * InteractionHistoryService} rather than re-querying {@code InteractionHistoryRepository}
 * directly, so the aggregate logic lives in exactly one place. Backs {@code GET
 * /api/v1/interaction/metrics} and {@code GET /api/v1/interaction/statistics}.
 */
@Service
public class InteractionMetricsService {

    private final InteractionMetrics metrics;
    private final InteractionHistoryService historyService;

    public InteractionMetricsService(InteractionMetrics metrics, InteractionHistoryService historyService) {
        this.metrics = metrics;
        this.historyService = historyService;
    }

    public InteractionMetrics.InteractionMetricsSnapshot metrics() {
        return metrics.snapshot();
    }

    public InteractionStatistics statistics() {
        return historyService.statistics();
    }
}
