package com.smart.tutor.strategy;
import org.springframework.stereotype.Component;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.DoubleAdder;
import java.util.concurrent.atomic.LongAdder;
/**
 * Strategy Metrics (Chapter 9D -- Strategy Selection Engine).
 *
 * Atomic counters tracking selection call count, selection time,
 * confidence, reliability, and per-strategy-type distribution -- this
 * chapter's counterpart to {@code LearningDiagnosisMetrics}. Called
 * only by {@link StrategySelectionService}, the one orchestrating
 * service that runs the evaluate-rank-assemble pipeline end-to-end;
 * nothing here mutates a StrategyResult or influences any selection
 * outcome -- this is purely observability.
 *
 * LongAdder/DoubleAdder rather than AtomicLong/synchronized counters --
 * same rationale as {@code LearningDiagnosisMetrics}: these are
 * write-heavy, read-rarely (only on a {@code /metrics} scrape)
 * counters, safe for concurrent selection calls.
 */
@Component
public class StrategyMetrics {
    private final LongAdder selectionCount = new LongAdder();
    private final LongAdder totalSelectionTimeNanos = new LongAdder();
    private final LongAdder confidenceSampleCount = new LongAdder();
    private final DoubleAdder totalConfidence = new DoubleAdder();
    private final LongAdder reliableCount = new LongAdder();
    private final LongAdder failureCount = new LongAdder();
    private final Map<String, LongAdder> selectedStrategyCounts = new ConcurrentHashMap<>();
    /** Called once per StrategySelectionEngine#select invocation that completes successfully. */
    public void recordSelection(long selectionTimeNanos, double confidenceOverall, boolean reliable, String selectedStrategy) {
        selectionCount.increment();
        totalSelectionTimeNanos.add(selectionTimeNanos);
        confidenceSampleCount.increment();
        totalConfidence.add(confidenceOverall);
        if (reliable) {
            reliableCount.increment();
        }
        selectedStrategyCounts.computeIfAbsent(selectedStrategy, k -> new LongAdder()).increment();
    }
    /** Called once per StrategySelectionService#select call that throws, so failure rate is
     * visible alongside successful-selection throughput on the same snapshot. */
    public void recordFailure() {
        failureCount.increment();
    }
    public StrategyMetricsSnapshot snapshot() {
        long selections = selectionCount.sum();
        long confidenceSamples = confidenceSampleCount.sum();
        double avgSelectionTimeMillis = selections == 0 ? 0.0 : nanosToMillis(totalSelectionTimeNanos.sum()) / selections;
        double avgConfidence = confidenceSamples == 0 ? 0.0 : totalConfidence.sum() / confidenceSamples;
        double reliableRate = confidenceSamples == 0 ? 0.0 : (double) reliableCount.sum() / confidenceSamples;
        Map<String, Long> strategyDistribution = new ConcurrentHashMap<>();
        selectedStrategyCounts.forEach((strategy, adder) -> strategyDistribution.put(strategy, adder.sum()));
        return new StrategyMetricsSnapshot(selections, avgSelectionTimeMillis, failureCount.sum(),
                avgConfidence, reliableRate, Map.copyOf(strategyDistribution));
    }
    private double nanosToMillis(long nanos) {
        return nanos / 1_000_000.0;
    }
    public record StrategyMetricsSnapshot(
            long totalSelections,
            double averageSelectionTimeMillis,
            long totalFailures,
            double averageConfidence,
            double reliableRate,
            Map<String, Long> selectedStrategyDistribution
    ) {
    }
}
