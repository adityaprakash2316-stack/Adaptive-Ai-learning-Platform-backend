package com.smart.tutor.diagnosis;

import org.springframework.stereotype.Service;

/**
 * Learning Diagnosis Metrics Service (Chapter 9C -- Learning Diagnosis Engine).
 *
 * The Service Layer {@code LearningDiagnosisController}'s
 * {@code /metrics} and {@code /statistics} endpoints depend on --
 * matching this codebase's "controllers never read a metrics component
 * directly" convention (see {@code ReasoningMetricsService} in Chapter
 * 9B). Splits the two questions {@link LearningDiagnosisMetrics} and
 * {@link LearningDiagnosisStatistics} each answer into their own read
 * methods here rather than merging them into one payload, since one is
 * a live, in-memory, restart-resetting counter set and the other is a
 * durable aggregate over {@link LearningDiagnosisHistoryService} --
 * collapsing them would make it unclear to a caller which numbers
 * survive a restart.
 */
@Service
public class LearningDiagnosisMetricsService {

    private final LearningDiagnosisMetrics metrics;
    private final LearningDiagnosisHistoryService historyService;

    public LearningDiagnosisMetricsService(LearningDiagnosisMetrics metrics, LearningDiagnosisHistoryService historyService) {
        this.metrics = metrics;
        this.historyService = historyService;
    }

    /** Live, in-process counters -- resets on restart. Backs {@code GET /api/v1/diagnosis/metrics}. */
    public LearningDiagnosisMetrics.LearningDiagnosisMetricsSnapshot metrics() {
        return metrics.snapshot();
    }

    /** Durable aggregates over every Learning Diagnosis History row ever written -- survives
     * a restart. Backs {@code GET /api/v1/diagnosis/statistics}. */
    public LearningDiagnosisStatistics statistics() {
        return historyService.statistics();
    }
}
