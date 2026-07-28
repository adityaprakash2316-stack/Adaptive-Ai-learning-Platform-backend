package com.smart.tutor.interaction;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

/**
 * Unit tests for {@link InteractionMetricsService} (Chapter 10D -- Student Interaction Engine,
 * "Metrics Tests" category from the chapter brief's TESTING section).
 *
 * <p>Verifies this facade delegates {@link InteractionMetricsService#metrics()} to {@link
 * InteractionMetrics} (live) and {@link InteractionMetricsService#statistics()} to {@link
 * InteractionHistoryService} (durable) without any logic of its own -- mirroring {@code
 * LessonMetricsServiceTest}'s coverage style from Chapter 10C.
 */
@ExtendWith(MockitoExtension.class)
class InteractionMetricsServiceTest {

    @Mock
    private InteractionMetrics metrics;

    @Mock
    private InteractionHistoryService historyService;

    private InteractionMetricsService service;

    @BeforeEach
    void setUp() {
        service = new InteractionMetricsService(metrics, historyService);
    }

    @Test
    void metricsDelegatesToInteractionMetricsSnapshot() {
        InteractionMetrics.InteractionMetricsSnapshot snapshot =
                new InteractionMetrics.InteractionMetricsSnapshot(3, 10, 6, 2, 1, 1, 1, 0.7, 0.6);
        when(metrics.snapshot()).thenReturn(snapshot);

        assertThat(service.metrics()).isSameAs(snapshot);
    }

    @Test
    void statisticsDelegatesToHistoryService() {
        InteractionStatistics statistics = new InteractionStatistics(1, 0.7, Map.of("CORRECT", 1L));
        when(historyService.statistics()).thenReturn(statistics);

        assertThat(service.statistics()).isSameAs(statistics);
    }
}
