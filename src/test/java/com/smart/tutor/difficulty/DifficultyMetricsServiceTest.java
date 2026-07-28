package com.smart.tutor.difficulty;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DifficultyMetricsServiceTest {

    @Mock
    private DifficultyMetrics metrics;

    private DifficultyMetricsService service;

    @BeforeEach
    void setUp() {
        service = new DifficultyMetricsService(metrics);
    }

    @Test
    void snapshotDelegatesToDifficultyMetrics() {
        DifficultyMetrics.Snapshot snapshot = new DifficultyMetrics.Snapshot(10, 0.6, 0.5, 4, 3, 3);
        when(metrics.snapshot()).thenReturn(snapshot);

        DifficultyMetrics.Snapshot result = service.snapshot();

        assertThat(result).isSameAs(snapshot);
        verify(metrics).snapshot();
    }
}
