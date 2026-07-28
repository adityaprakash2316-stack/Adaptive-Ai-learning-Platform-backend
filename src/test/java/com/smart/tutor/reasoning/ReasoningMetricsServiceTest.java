package com.smart.tutor.reasoning;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Reasoning Metrics Service tests (Chapter 9B).
 *
 * Confirms {@link ReasoningMetricsService} keeps the two questions it
 * fronts -- live in-process counters ({@link ReasoningMetrics}) vs.
 * durable aggregates ({@link ReasoningHistoryService#statistics()}) --
 * cleanly separated rather than merging them, per its own javadoc.
 */
class ReasoningMetricsServiceTest {

    private ReasoningMetrics metrics;
    private ReasoningHistoryService historyService;
    private ReasoningMetricsService service;

    @BeforeEach
    void setUp() {
        metrics = mock(ReasoningMetrics.class);
        historyService = mock(ReasoningHistoryService.class);
        service = new ReasoningMetricsService(metrics, historyService);
    }

    @Test
    void metricsDelegatesToLiveMetricsSnapshotNotHistoryService() {
        ReasoningMetrics.ReasoningMetricsSnapshot snapshot = new ReasoningMetrics.ReasoningMetricsSnapshot(
                5L, 1.2, 0L, 0.7, 0.8, java.util.Map.of("STABLE", 5L));
        when(metrics.snapshot()).thenReturn(snapshot);

        ReasoningMetrics.ReasoningMetricsSnapshot result = service.metrics();

        assertSame(snapshot, result);
        verify(metrics, times(1)).snapshot();
        verifyNoInteractions(historyService);
    }

    @Test
    void statisticsDelegatesToHistoryServiceNotLiveMetrics() {
        ReasoningStatistics stats = new ReasoningStatistics(10L, java.util.Map.of("STABLE", 10L),
                0.6, 0.5, 0.55, 0.7);
        when(historyService.statistics()).thenReturn(stats);

        ReasoningStatistics result = service.statistics();

        assertSame(stats, result);
        verify(historyService, times(1)).statistics();
        verifyNoInteractions(metrics);
    }
}
