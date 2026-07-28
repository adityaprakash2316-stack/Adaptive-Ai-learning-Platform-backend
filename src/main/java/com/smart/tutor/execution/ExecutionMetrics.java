package com.smart.tutor.execution;

import org.springframework.stereotype.Component;

import java.util.concurrent.atomic.DoubleAdder;
import java.util.concurrent.atomic.LongAdder;

/**
 * Execution Metrics (Chapter 9F -- Execution Plan Generator).
 *
 * <p>Live, in-process counters -- resets on restart, distinct from the durable {@link
 * ExecutionStatistics} {@link ExecutionHistoryService} computes from stored rows. Mirrors {@code
 * PlanningMetrics}'s role exactly. Thread-safe via {@link LongAdder}/{@link DoubleAdder}, since
 * execution plan generation requests can run concurrently across sessions.
 */
@Component
public class ExecutionMetrics {

    private final LongAdder totalPlansGenerated = new LongAdder();
    private final LongAdder totalGenerationFailures = new LongAdder();
    private final LongAdder validPlanCount = new LongAdder();
    private final LongAdder invalidPlanCount = new LongAdder();
    private final DoubleAdder confidenceSum = new DoubleAdder();

    public void recordPlanGenerated(boolean valid, double confidenceOverall) {
        totalPlansGenerated.increment();
        confidenceSum.add(confidenceOverall);
        if (valid) {
            validPlanCount.increment();
        } else {
            invalidPlanCount.increment();
        }
    }

    public void recordGenerationFailure() {
        totalGenerationFailures.increment();
    }

    public ExecutionMetricsSnapshot snapshot() {
        long total = totalPlansGenerated.sum();
        double averageConfidence = total == 0 ? 0.0 : confidenceSum.sum() / total;
        return new ExecutionMetricsSnapshot(
                total, totalGenerationFailures.sum(), averageConfidence, validPlanCount.sum(), invalidPlanCount.sum());
    }

    public record ExecutionMetricsSnapshot(
            long totalPlansGenerated,
            long totalGenerationFailures,
            double averageConfidenceOverall,
            long validPlanCount,
            long invalidPlanCount) {
    }
}
