package com.smart.tutor.diagnosis;

import java.util.Map;

/**
 * Learning Diagnosis Statistics (Chapter 9C -- Learning Diagnosis Engine).
 *
 * The chapter brief's {@code GET /api/v1/diagnosis/statistics} payload --
 * deliberately distinct from {@link LearningDiagnosisMetrics.LearningDiagnosisMetricsSnapshot}:
 * {@code LearningDiagnosisMetrics} answers "how is the live process
 * performing right now" (write-heavy atomic counters, reset on
 * restart); {@code LearningDiagnosisStatistics} answers "what does the
 * durable Learning Diagnosis History table say about outcomes so far"
 * (aggregates computed from {@code com.smart.tutor.model.LearningDiagnosisHistory},
 * survives a restart). Pure data holder, no behavior -- {@link
 * LearningDiagnosisHistoryService} is the only place that computes one
 * of these.
 */
public record LearningDiagnosisStatistics(
        long totalDiagnoses,
        Map<String, Long> learningStyleDistribution,
        Map<String, Long> learningFoundationDistribution,
        double averageConfidenceOverall,
        double averageSourceReliability,
        double averageClassificationConsistency
) {
    public static LearningDiagnosisStatistics empty() {
        return new LearningDiagnosisStatistics(0L, Map.of(), Map.of(), 0.0, 0.0, 0.0);
    }
}
