package com.smart.tutor.strategy;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Strategy Metrics Service tests (Chapter 9D).
 *
 * Confirms {@link StrategyMetricsService} keeps the two questions it
 * fronts -- live in-process counters ({@link StrategyMetrics}) vs.
 * durable aggregates ({@link StrategyHistoryService#statistics()}) --
 * cleanly separated rather than merging them, per its own javadoc.
 * Mirrors {@code LearningDiagnosisMetricsServiceTest}'s own shape.
 */
class StrategyMetricsServiceTest {

    private StrategyMetrics metrics;
    private StrategyHistoryService historyService;
    private StrategyMetricsService service;

    @BeforeEach
    void setUp() {
        metrics = mock(StrategyMetrics.class);
        historyService = mock(StrategyHistoryService.class);
        service = new StrategyMetricsService(metrics, historyService);
    }

    @Test
    void metricsDelegatesToLiveMetricsSnapshotNotHistoryService() {
        StrategyMetrics.StrategyMetricsSnapshot snapshot =
                new StrategyMetrics.StrategyMetricsSnapshot(5L, 1.2, 0L, 0.7, 0.8,
                        java.util.Map.of("VISUAL_LEARNING", 5L));
        when(metrics.snapshot()).thenReturn(snapshot);

        StrategyMetrics.StrategyMetricsSnapshot result = service.metrics();

        assertSame(snapshot, result);
        verify(metrics, times(1)).snapshot();
        verifyNoInteractions(historyService);
    }

    @Test
    void statisticsDelegatesToHistoryServiceNotLiveMetrics() {
        StrategyStatistics stats = new StrategyStatistics(10L,
                java.util.Map.of("VISUAL_LEARNING", 10L), 0.6, 0.5, 0.55);
        when(historyService.statistics()).thenReturn(stats);

        StrategyStatistics result = service.statistics();

        assertSame(stats, result);
        verify(historyService, times(1)).statistics();
        verifyNoInteractions(metrics);
    }
}
