package com.smart.tutor.diagnosis;

import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.DoubleAdder;
import java.util.concurrent.atomic.LongAdder;

/**
 * Learning Diagnosis Metrics (Chapter 9C -- Learning Diagnosis Engine).
 *
 * Atomic counters tracking diagnosis call count, analysis time,
 * confidence, reliability, and per-learning-style distribution --
 * this chapter's counterpart to {@code ReasoningMetrics}. Called only
 * by {@link LearningDiagnosisService}, the one orchestrating service
 * that runs the extract-analyze-assemble pipeline end-to-end; nothing
 * here mutates a LearningDiagnosisResult or influences any diagnosis
 * outcome -- this is purely observability.
 *
 * LongAdder/DoubleAdder rather than AtomicLong/synchronized counters --
 * same rationale as {@code ReasoningMetrics}: these are write-heavy,
 * read-rarely (only on a {@code /metrics} scrape) counters, safe for
 * concurrent diagnosis calls.
 */
@Component
public class LearningDiagnosisMetrics {

    private final LongAdder diagnosisCount = new LongAdder();
    private final LongAdder totalAnalysisTimeNanos = new LongAdder();

    private final LongAdder confidenceSampleCount = new LongAdder();
    private final DoubleAdder totalConfidence = new DoubleAdder();
    private final LongAdder reliableCount = new LongAdder();

    private final LongAdder failureCount = new LongAdder();

    private final Map<String, LongAdder> learningStyleCounts = new ConcurrentHashMap<>();

    /** Called once per LearningDiagnosisEngine#diagnose invocation that completes successfully. */
    public void recordDiagnosis(long analysisTimeNanos, double confidenceOverall, boolean reliable, String learningStyle) {
        diagnosisCount.increment();
        totalAnalysisTimeNanos.add(analysisTimeNanos);

        confidenceSampleCount.increment();
        totalConfidence.add(confidenceOverall);
        if (reliable) {
            reliableCount.increment();
        }

        learningStyleCounts.computeIfAbsent(learningStyle, k -> new LongAdder()).increment();
    }

    /** Called once per LearningDiagnosisService#diagnose call that throws, so failure rate is
     * visible alongside successful-diagnosis throughput on the same snapshot. */
    public void recordFailure() {
        failureCount.increment();
    }

    public LearningDiagnosisMetricsSnapshot snapshot() {
        long diagnoses = diagnosisCount.sum();
        long confidenceSamples = confidenceSampleCount.sum();

        double avgAnalysisTimeMillis = diagnoses == 0 ? 0.0 : nanosToMillis(totalAnalysisTimeNanos.sum()) / diagnoses;
        double avgConfidence = confidenceSamples == 0 ? 0.0 : totalConfidence.sum() / confidenceSamples;
        double reliableRate = confidenceSamples == 0 ? 0.0 : (double) reliableCount.sum() / confidenceSamples;

        Map<String, Long> styleDistribution = new ConcurrentHashMap<>();
        learningStyleCounts.forEach((style, adder) -> styleDistribution.put(style, adder.sum()));

        return new LearningDiagnosisMetricsSnapshot(diagnoses, avgAnalysisTimeMillis, failureCount.sum(),
                avgConfidence, reliableRate, Map.copyOf(styleDistribution));
    }

    private double nanosToMillis(long nanos) {
        return nanos / 1_000_000.0;
    }

    public record LearningDiagnosisMetricsSnapshot(
            long totalDiagnoses,
            double averageAnalysisTimeMillis,
            long totalFailures,
            double averageConfidence,
            double reliableRate,
            Map<String, Long> learningStyleDistribution
    ) {
    }
}
