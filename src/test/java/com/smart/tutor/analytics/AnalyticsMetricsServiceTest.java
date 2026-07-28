package com.smart.tutor.analytics;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AnalyticsMetricsServiceTest {

    @Mock
    private LearningMetrics metrics;

    private AnalyticsMetricsService service;

    @BeforeEach
    void setUp() {
        service = new AnalyticsMetricsService(metrics);
    }

    @Test
    void snapshotDelegatesToLearningMetrics() {
        LearningMetrics.Snapshot snapshot = new LearningMetrics.Snapshot(10, 0.5, 0.6, 0.7, 0.8, 0.9, 0.4, 20);
        when(metrics.snapshot()).thenReturn(snapshot);

        LearningMetrics.Snapshot result = service.snapshot();

        assertThat(result).isSameAs(snapshot);
        verify(metrics).snapshot();
    }
}
