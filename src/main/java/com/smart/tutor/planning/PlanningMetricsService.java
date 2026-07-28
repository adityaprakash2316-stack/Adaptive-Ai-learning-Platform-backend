package com.smart.tutor.planning;

import org.springframework.stereotype.Service;

/**
 * Planning Metrics Service (Chapter 9E -- Execution Planning Engine).
 *
 * <p>Facade over {@link PlanningMetrics} (live) and {@link PlanningHistoryService} (durable),
 * mirroring {@code StrategyMetricsService}'s role: {@link #metrics()} answers "what's happened
 * since this process started", {@link #statistics()} answers "what's true across every
 * blueprint ever stored". Delegates {@link #statistics()} to {@link PlanningHistoryService}
 * rather than re-querying {@code PlanningHistoryRepository} directly, so the aggregate logic
 * lives in exactly one place.
 */
@Service
public class PlanningMetricsService {

    private final PlanningMetrics metrics;
    private final PlanningHistoryService historyService;

    public PlanningMetricsService(PlanningMetrics metrics, PlanningHistoryService historyService) {
        this.metrics = metrics;
        this.historyService = historyService;
    }

    public PlanningMetrics.PlanningMetricsSnapshot metrics() {
        return metrics.snapshot();
    }

    public PlanningStatistics statistics() {
        return historyService.statistics();
    }
}
