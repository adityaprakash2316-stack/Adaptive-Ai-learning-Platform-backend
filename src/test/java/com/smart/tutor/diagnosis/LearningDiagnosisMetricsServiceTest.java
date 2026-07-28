package com.smart.tutor.diagnosis;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Learning Diagnosis Metrics Service tests (Chapter 9C).
 *
 * Confirms {@link LearningDiagnosisMetricsService} keeps the two
 * questions it fronts -- live in-process counters ({@link
 * LearningDiagnosisMetrics}) vs. durable aggregates ({@link
 * LearningDiagnosisHistoryService#statistics()}) -- cleanly separated
 * rather than merging them, per its own javadoc. Mirrors {@code
 * ReasoningMetricsServiceTest}'s own shape.
 */
class LearningDiagnosisMetricsServiceTest {

    private LearningDiagnosisMetrics metrics;
    private LearningDiagnosisHistoryService historyService;
    private LearningDiagnosisMetricsService service;

    @BeforeEach
    void setUp() {
        metrics = mock(LearningDiagnosisMetrics.class);
        historyService = mock(LearningDiagnosisHistoryService.class);
        service = new LearningDiagnosisMetricsService(metrics, historyService);
    }

    @Test
    void metricsDelegatesToLiveMetricsSnapshotNotHistoryService() {
        LearningDiagnosisMetrics.LearningDiagnosisMetricsSnapshot snapshot =
                new LearningDiagnosisMetrics.LearningDiagnosisMetricsSnapshot(
                        5L, 1.2, 0L, 0.7, 0.8, java.util.Map.of("READING", 5L));
        when(metrics.snapshot()).thenReturn(snapshot);

        LearningDiagnosisMetrics.LearningDiagnosisMetricsSnapshot result = service.metrics();

        assertSame(snapshot, result);
        verify(metrics, times(1)).snapshot();
        verifyNoInteractions(historyService);
    }

    @Test
    void statisticsDelegatesToHistoryServiceNotLiveMetrics() {
        LearningDiagnosisStatistics stats = new LearningDiagnosisStatistics(10L,
                java.util.Map.of("READING", 10L), java.util.Map.of("STRONG", 10L), 0.6, 0.5, 0.55);
        when(historyService.statistics()).thenReturn(stats);

        LearningDiagnosisStatistics result = service.statistics();

        assertSame(stats, result);
        verify(historyService, times(1)).statistics();
        verifyNoInteractions(metrics);
    }
}
