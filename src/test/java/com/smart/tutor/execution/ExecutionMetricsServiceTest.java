package com.smart.tutor.execution;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

/**
 * Unit tests for {@link ExecutionMetricsService}.
 *
 * <p>Verifies the facade delegates {@link ExecutionMetricsService#metrics()} to {@link
 * ExecutionMetrics#snapshot()} and {@link ExecutionMetricsService#statistics()} to {@link
 * ExecutionHistoryService#statistics()}, without recomputing either itself, mirroring {@code
 * PlanningMetricsServiceTest} in Chapter 9E.
 */
@ExtendWith(MockitoExtension.class)
class ExecutionMetricsServiceTest {

    @Mock
    private ExecutionMetrics metrics;

    @Mock
    private ExecutionHistoryService historyService;

    private ExecutionMetricsService service;

    @BeforeEach
    void setUp() {
        service = new ExecutionMetricsService(metrics, historyService);
    }

    @Test
    void metricsDelegatesToExecutionMetricsSnapshot() {
        ExecutionMetrics.ExecutionMetricsSnapshot snapshot =
                new ExecutionMetrics.ExecutionMetricsSnapshot(5, 1, 0.8, 4, 1);
        when(metrics.snapshot()).thenReturn(snapshot);

        assertThat(service.metrics()).isSameAs(snapshot);
    }

    @Test
    void statisticsDelegatesToHistoryServiceStatistics() {
        ExecutionStatistics statistics = new ExecutionStatistics(5, 0.8, 0.9, Map.of("VALID", 4L, "INVALID", 1L));
        when(historyService.statistics()).thenReturn(statistics);

        assertThat(service.statistics()).isSameAs(statistics);
    }
}
