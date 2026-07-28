package com.smart.tutor.planning;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

/**
 * Unit tests for {@link PlanningMetricsService}.
 *
 * <p>Verifies the facade delegates {@link PlanningMetricsService#metrics()} to {@link
 * PlanningMetrics#snapshot()} and {@link PlanningMetricsService#statistics()} to {@link
 * PlanningHistoryService#statistics()}, without recomputing either itself.
 */
@ExtendWith(MockitoExtension.class)
class PlanningMetricsServiceTest {

    @Mock
    private PlanningMetrics metrics;

    @Mock
    private PlanningHistoryService historyService;

    private PlanningMetricsService service;

    @BeforeEach
    void setUp() {
        service = new PlanningMetricsService(metrics, historyService);
    }

    @Test
    void metricsDelegatesToPlanningMetricsSnapshot() {
        PlanningMetrics.PlanningMetricsSnapshot snapshot =
                new PlanningMetrics.PlanningMetricsSnapshot(5, 1, 0.8, Map.of("VISUAL_LEARNING", 5L));
        when(metrics.snapshot()).thenReturn(snapshot);

        assertThat(service.metrics()).isSameAs(snapshot);
    }

    @Test
    void statisticsDelegatesToHistoryServiceStatistics() {
        PlanningStatistics statistics = new PlanningStatistics(5, 0.8, 1.0, Map.of("VISUAL_LEARNING", 5L));
        when(historyService.statistics()).thenReturn(statistics);

        assertThat(service.statistics()).isSameAs(statistics);
    }
}
