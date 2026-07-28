package com.smart.tutor.adaptive;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

/**
 * Unit tests for {@link TutorMetricsService}.
 *
 * <p>Verifies the facade delegates {@link TutorMetricsService#metrics()} to {@link
 * TutorMetrics#snapshot()} and {@link TutorMetricsService#statistics()} to {@link
 * TutorHistoryService#statistics()}, without recomputing either itself -- mirroring {@code
 * ExecutionMetricsServiceTest} in Chapter 9F.
 */
@ExtendWith(MockitoExtension.class)
class TutorMetricsServiceTest {

    @Mock
    private TutorMetrics metrics;

    @Mock
    private TutorHistoryService historyService;

    private TutorMetricsService service;

    @BeforeEach
    void setUp() {
        service = new TutorMetricsService(metrics, historyService);
    }

    @Test
    void metricsDelegatesToTutorMetricsSnapshot() {
        TutorMetrics.TutorMetricsSnapshot snapshot =
                new TutorMetrics.TutorMetricsSnapshot(5, 3, 1, 2, 80.0);
        when(metrics.snapshot()).thenReturn(snapshot);

        assertThat(service.metrics()).isSameAs(snapshot);
    }

    @Test
    void statisticsDelegatesToHistoryServiceStatistics() {
        TutorStatistics statistics = new TutorStatistics(5, 80.0, Map.of("COMPLETED", 3L, "CANCELLED", 2L));
        when(historyService.statistics()).thenReturn(statistics);

        assertThat(service.statistics()).isSameAs(statistics);
    }
}
