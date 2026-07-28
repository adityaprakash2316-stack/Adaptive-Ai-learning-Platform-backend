package com.smart.tutor.diagnosis;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Learning Diagnosis Metrics tests (Chapter 9C).
 *
 * Verifies the atomic counters in {@link LearningDiagnosisMetrics}
 * accumulate correctly and that {@link LearningDiagnosisMetrics#snapshot()}
 * derives its averages/rates safely, including the empty-state (zero
 * diagnoses) case where dividing by a sample count would otherwise be a
 * divide-by-zero. Mirrors {@code ReasoningMetricsTest}'s own shape.
 */
class LearningDiagnosisMetricsTest {

    @Test
    void snapshotOnFreshMetricsIsAllZero() {
        LearningDiagnosisMetrics metrics = new LearningDiagnosisMetrics();

        LearningDiagnosisMetrics.LearningDiagnosisMetricsSnapshot snapshot = metrics.snapshot();

        assertEquals(0L, snapshot.totalDiagnoses());
        assertEquals(0.0, snapshot.averageAnalysisTimeMillis());
        assertEquals(0L, snapshot.totalFailures());
        assertEquals(0.0, snapshot.averageConfidence());
        assertEquals(0.0, snapshot.reliableRate());
        assertTrue(snapshot.learningStyleDistribution().isEmpty());
    }

    @Test
    void recordDiagnosisAccumulatesCountsAndAverages() {
        LearningDiagnosisMetrics metrics = new LearningDiagnosisMetrics();

        metrics.recordDiagnosis(1_000_000L, 0.8, true, "READING");
        metrics.recordDiagnosis(3_000_000L, 0.4, false, "VISUAL");

        LearningDiagnosisMetrics.LearningDiagnosisMetricsSnapshot snapshot = metrics.snapshot();

        assertEquals(2L, snapshot.totalDiagnoses());
        assertEquals(2.0, snapshot.averageAnalysisTimeMillis(), 1e-6);
        assertEquals(0.6, snapshot.averageConfidence(), 1e-9);
        assertEquals(0.5, snapshot.reliableRate(), 1e-9);
        assertEquals(1L, snapshot.learningStyleDistribution().get("READING"));
        assertEquals(1L, snapshot.learningStyleDistribution().get("VISUAL"));
    }

    @Test
    void recordFailureIncrementsFailureCountIndependentlyOfDiagnosisCount() {
        LearningDiagnosisMetrics metrics = new LearningDiagnosisMetrics();

        metrics.recordFailure();
        metrics.recordFailure();
        metrics.recordDiagnosis(1_000_000L, 0.9, true, "CODE_ORIENTED");

        LearningDiagnosisMetrics.LearningDiagnosisMetricsSnapshot snapshot = metrics.snapshot();

        assertEquals(2L, snapshot.totalFailures());
        assertEquals(1L, snapshot.totalDiagnoses());
    }

    @Test
    void learningStyleDistributionAccumulatesRepeatedStylesTogether() {
        LearningDiagnosisMetrics metrics = new LearningDiagnosisMetrics();

        metrics.recordDiagnosis(1_000_000L, 0.5, true, "THEORY_ORIENTED");
        metrics.recordDiagnosis(1_000_000L, 0.5, true, "THEORY_ORIENTED");
        metrics.recordDiagnosis(1_000_000L, 0.5, true, "KINESTHETIC");

        LearningDiagnosisMetrics.LearningDiagnosisMetricsSnapshot snapshot = metrics.snapshot();

        assertEquals(2L, snapshot.learningStyleDistribution().get("THEORY_ORIENTED"));
        assertEquals(1L, snapshot.learningStyleDistribution().get("KINESTHETIC"));
    }
}
