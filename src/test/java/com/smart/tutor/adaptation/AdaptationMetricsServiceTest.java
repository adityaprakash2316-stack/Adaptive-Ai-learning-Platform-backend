package com.smart.tutor.adaptation;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AdaptationMetricsServiceTest {

    @Mock
    private AdaptationMetrics metrics;
    @Mock
    private AdaptationHistoryService historyService;

    private AdaptationMetricsService service;

    @BeforeEach
    void setUp() {
        service = new AdaptationMetricsService(metrics, historyService);
    }

    @Test
    void metricsDelegatesToAdaptationMetricsSnapshot() {
        AdaptationMetrics.AdaptationMetricsSnapshot snapshot = new AdaptationMetrics.AdaptationMetricsSnapshot(
                10, 2, 2, 2, 2, 2, 5, 3, 0.6);
        when(metrics.snapshot()).thenReturn(snapshot);

        assertThat(service.metrics()).isSameAs(snapshot);
    }

    @Test
    void statisticsDelegatesToAdaptationHistoryServiceStatistics() {
        AdaptationStatistics statistics = new AdaptationStatistics(5, 0.6, Map.of("PROFICIENT", 5L));
        when(historyService.statistics()).thenReturn(statistics);

        assertThat(service.statistics()).isSameAs(statistics);
    }
}
