package com.smart.tutor.recommendation;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RecommendationMetricsServiceTest {

    @Mock
    private RecommendationMetrics metrics;

    private RecommendationMetricsService service;

    @BeforeEach
    void setUp() {
        service = new RecommendationMetricsService(metrics);
    }

    @Test
    void snapshotDelegatesToRecommendationMetrics() {
        RecommendationMetrics.Snapshot snapshot = new RecommendationMetrics.Snapshot(10, 0.6, 0.5, 20, 15, 10, 5);
        when(metrics.snapshot()).thenReturn(snapshot);

        RecommendationMetrics.Snapshot result = service.snapshot();

        assertThat(result).isSameAs(snapshot);
        verify(metrics).snapshot();
    }
}
