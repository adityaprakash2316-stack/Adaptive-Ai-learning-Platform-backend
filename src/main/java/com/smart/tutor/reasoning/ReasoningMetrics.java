package com.smart.tutor.reasoning;

import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.DoubleAdder;
import java.util.concurrent.atomic.LongAdder;

/**
 * Reasoning Metrics (Chapter 9B -- AI Reasoning Engine, Half 2).
 *
 * Atomic counters tracking reasoning call count, analysis time,
 * confidence, reliability, and per-learning-state distribution --
 * Chapter 9B's counterpart to {@code DecisionContextMetrics}. Called by
 * {@link ReasoningService}, the one orchestrating service that runs the
 * extract-analyze-assemble pipeline end-to-end; nothing here mutates a
 * ReasoningResult or influences any reasoning outcome, this is purely
 * observability.
 *
 * LongAdder/DoubleAdder rather than AtomicLong/synchronized counters --
 * same rationale as {@code DecisionContextMetrics}: these are
 * write-heavy, read-rarely (only on a {@code /metrics} scrape) counters.
 */
@Component
public class ReasoningMetrics {

    private final LongAdder analysisCount = new LongAdder();
    private final LongAdder totalAnalysisTimeNanos = new LongAdder();

    private final LongAdder confidenceSampleCount = new LongAdder();
    private final DoubleAdder totalConfidence = new DoubleAdder();
    private final LongAdder reliableCount = new LongAdder();

    private final LongAdder failureCount = new LongAdder();

    private final Map<String, LongAdder> learningStateCounts = new ConcurrentHashMap<>();

    /** Called once per ReasoningEngine#reason invocation that completes successfully. */
    public void recordAnalysis(long analysisTimeNanos, double confidenceOverall, boolean reliable, String learningState) {
        analysisCount.increment();
        totalAnalysisTimeNanos.add(analysisTimeNanos);

        confidenceSampleCount.increment();
        totalConfidence.add(confidenceOverall);
        if (reliable) {
            reliableCount.increment();
        }

        learningStateCounts.computeIfAbsent(learningState, k -> new LongAdder()).increment();
    }

    /** Called once per ReasoningService#analyze call that throws, so failure rate is visible
     * alongside successful-analysis throughput on the same snapshot. */
    public void recordFailure() {
        failureCount.increment();
    }

    public ReasoningMetricsSnapshot snapshot() {
        long analyses = analysisCount.sum();
        long confidenceSamples = confidenceSampleCount.sum();

        double avgAnalysisTimeMillis = analyses == 0 ? 0.0 : nanosToMillis(totalAnalysisTimeNanos.sum()) / analyses;
        double avgConfidence = confidenceSamples == 0 ? 0.0 : totalConfidence.sum() / confidenceSamples;
        double reliableRate = confidenceSamples == 0 ? 0.0 : (double) reliableCount.sum() / confidenceSamples;

        Map<String, Long> stateDistribution = new ConcurrentHashMap<>();
        learningStateCounts.forEach((state, adder) -> stateDistribution.put(state, adder.sum()));

        return new ReasoningMetricsSnapshot(analyses, avgAnalysisTimeMillis, failureCount.sum(),
                avgConfidence, reliableRate, Map.copyOf(stateDistribution));
    }

    private double nanosToMillis(long nanos) {
        return nanos / 1_000_000.0;
    }

    public record ReasoningMetricsSnapshot(
            long totalAnalyses,
            double averageAnalysisTimeMillis,
            long totalFailures,
            double averageConfidence,
            double reliableRate,
            Map<String, Long> learningStateDistribution
    ) {
    }
}
