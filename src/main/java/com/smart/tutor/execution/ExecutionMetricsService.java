package com.smart.tutor.execution;

import org.springframework.stereotype.Service;

/**
 * Execution Metrics Service (Chapter 9F -- Execution Plan Generator).
 *
 * <p>Facade over {@link ExecutionMetrics} (live) and {@link ExecutionHistoryService} (durable),
 * mirroring {@code PlanningMetricsService}'s role: {@link #metrics()} answers "what's happened
 * since this process started", {@link #statistics()} answers "what's true across every
 * execution plan ever stored". Delegates {@link #statistics()} to {@link ExecutionHistoryService}
 * rather than re-querying {@code ExecutionHistoryRepository} directly, so the aggregate logic
 * lives in exactly one place.
 */
@Service
public class ExecutionMetricsService {

    private final ExecutionMetrics metrics;
    private final ExecutionHistoryService historyService;

    public ExecutionMetricsService(ExecutionMetrics metrics, ExecutionHistoryService historyService) {
        this.metrics = metrics;
        this.historyService = historyService;
    }

    public ExecutionMetrics.ExecutionMetricsSnapshot metrics() {
        return metrics.snapshot();
    }

    public ExecutionStatistics statistics() {
        return historyService.statistics();
    }
}
