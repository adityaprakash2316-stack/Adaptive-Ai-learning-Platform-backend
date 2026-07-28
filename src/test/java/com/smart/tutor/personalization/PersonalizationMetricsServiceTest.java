package com.smart.tutor.personalization;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PersonalizationMetricsServiceTest {

    @Mock
    private PersonalizationMetrics metrics;

    private PersonalizationMetricsService service;

    @BeforeEach
    void setUp() {
        service = new PersonalizationMetricsService(metrics);
    }

    @Test
    void snapshotDelegatesToPersonalizationMetrics() {
        PersonalizationMetrics.Snapshot snapshot = new PersonalizationMetrics.Snapshot(10, 0.6, 40, 30);
        when(metrics.snapshot()).thenReturn(snapshot);

        PersonalizationMetrics.Snapshot result = service.snapshot();

        assertThat(result).isSameAs(snapshot);
        verify(metrics).snapshot();
    }
}
