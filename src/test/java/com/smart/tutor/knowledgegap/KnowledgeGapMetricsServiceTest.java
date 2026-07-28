package com.smart.tutor.knowledgegap;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class KnowledgeGapMetricsServiceTest {

    @Mock
    private KnowledgeGapMetrics metrics;

    private KnowledgeGapMetricsService service;

    @BeforeEach
    void setUp() {
        service = new KnowledgeGapMetricsService(metrics);
    }

    @Test
    void snapshotDelegatesToKnowledgeGapMetrics() {
        KnowledgeGapMetrics.Snapshot snapshot = new KnowledgeGapMetrics.Snapshot(10, 0.6, 0.5, 4, 3, 2, 1, 1, 1);
        when(metrics.snapshot()).thenReturn(snapshot);

        KnowledgeGapMetrics.Snapshot result = service.snapshot();

        assertThat(result).isSameAs(snapshot);
        verify(metrics).snapshot();
    }
}
