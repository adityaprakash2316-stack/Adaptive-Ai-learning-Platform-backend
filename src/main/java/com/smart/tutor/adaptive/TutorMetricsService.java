package com.smart.tutor.adaptive;

import org.springframework.stereotype.Service;

/**
 * Tutor Metrics Service (Chapter 10A -- Adaptive Tutor Core).
 *
 * <p>Facade over {@link TutorMetrics} (live) and {@link TutorHistoryService} (durable), mirroring
 * {@code ExecutionMetricsService}'s role: {@link #metrics()} answers "what's happened since this
 * process started", {@link #statistics()} answers "what's true across every tutor session ever
 * ended". Delegates {@link #statistics()} to {@link TutorHistoryService} rather than re-querying
 * {@code TutorHistoryRepository} directly, so the aggregate logic lives in exactly one place.
 * Backs {@code GET /api/v1/tutor/metrics} and {@code GET /api/v1/tutor/statistics}.
 */
@Service
public class TutorMetricsService {

    private final TutorMetrics metrics;
    private final TutorHistoryService historyService;

    public TutorMetricsService(TutorMetrics metrics, TutorHistoryService historyService) {
        this.metrics = metrics;
        this.historyService = historyService;
    }

    public TutorMetrics.TutorMetricsSnapshot metrics() {
        return metrics.snapshot();
    }

    public TutorStatistics statistics() {
        return historyService.statistics();
    }
}
