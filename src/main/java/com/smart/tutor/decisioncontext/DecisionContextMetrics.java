package com.smart.tutor.decisioncontext;

import com.smart.tutor.decisioncontext.rule.RuleEvaluationReport;
import org.springframework.stereotype.Component;

import java.util.concurrent.atomic.DoubleAdder;
import java.util.concurrent.atomic.LongAdder;

/**
 * Decision Context Metrics (Chapter 9A).
 *
 * Atomic counters tracking context build time, validation time, rule
 * evaluations, satisfied-rule count, missing-context-fields count,
 * average prediction confidence, and average rule evaluation time --
 * per the chapter brief. Called by {@code DecisionContextService}, the
 * one orchestrating service that builds a DecisionContext end-to-end;
 * nothing here mutates a DecisionContext or influences any decision,
 * this is purely observability.
 *
 * LongAdder/DoubleAdder rather than AtomicLong/synchronized counters --
 * these are write-heavy, read-rarely (only on a /metrics scrape)
 * counters, exactly the case LongAdder/DoubleAdder are designed for.
 */
@Component
public class DecisionContextMetrics {

    private final LongAdder buildCount = new LongAdder();
    private final LongAdder totalBuildTimeNanos = new LongAdder();

    private final LongAdder validationCount = new LongAdder();
    private final LongAdder totalValidationTimeNanos = new LongAdder();
    private final LongAdder missingContextFieldsCount = new LongAdder();

    private final LongAdder totalRuleEvaluations = new LongAdder();
    private final LongAdder satisfiedRuleCount = new LongAdder();
    private final LongAdder totalRuleEvaluationTimeNanos = new LongAdder();

    private final LongAdder confidenceSampleCount = new LongAdder();
    private final DoubleAdder totalPredictionConfidence = new DoubleAdder();

    /** Called once per cache-miss build (a cache hit skips Builder/Assembler/Factory entirely,
     * so it doesn't count as a "build" here -- see DecisionContextCache's javadoc). */
    public void recordBuild(long buildTimeNanos) {
        buildCount.increment();
        totalBuildTimeNanos.add(buildTimeNanos);
    }

    /** Called once per DecisionValidator#validate call. findingCount feeds
     * missingContextFieldsCount directly since every non-policy finding in this chapter's
     * validator is, in practice, a "missing X" or "invalid X" finding. */
    public void recordValidation(long validationTimeNanos, int findingCount) {
        validationCount.increment();
        totalValidationTimeNanos.add(validationTimeNanos);
        missingContextFieldsCount.add(findingCount);
    }

    public void recordRuleEvaluation(RuleEvaluationReport report) {
        totalRuleEvaluations.add(report.results().size());
        satisfiedRuleCount.add(report.satisfiedCount());
        totalRuleEvaluationTimeNanos.add(report.totalEvaluationTimeNanos());
    }

    public void recordPredictionConfidence(double confidence) {
        confidenceSampleCount.increment();
        totalPredictionConfidence.add(confidence);
    }

    public MetricsSnapshot snapshot() {
        long builds = buildCount.sum();
        long validations = validationCount.sum();
        long ruleEvals = totalRuleEvaluations.sum();
        long confidenceSamples = confidenceSampleCount.sum();

        double avgBuildTimeMillis = builds == 0 ? 0.0 : nanosToMillis(totalBuildTimeNanos.sum()) / builds;
        double avgValidationTimeMillis = validations == 0 ? 0.0 : nanosToMillis(totalValidationTimeNanos.sum()) / validations;
        double avgRuleEvaluationTimeMillis = ruleEvals == 0 ? 0.0 : nanosToMillis(totalRuleEvaluationTimeNanos.sum()) / ruleEvals;
        double avgConfidence = confidenceSamples == 0 ? 0.0 : totalPredictionConfidence.sum() / confidenceSamples;

        return new MetricsSnapshot(builds, avgBuildTimeMillis, validations, avgValidationTimeMillis,
                missingContextFieldsCount.sum(), ruleEvals, satisfiedRuleCount.sum(),
                avgRuleEvaluationTimeMillis, avgConfidence);
    }

    private double nanosToMillis(long nanos) {
        return nanos / 1_000_000.0;
    }

    public record MetricsSnapshot(
            long totalBuilds,
            double averageBuildTimeMillis,
            long totalValidations,
            double averageValidationTimeMillis,
            long missingContextFieldsCount,
            long totalRuleEvaluations,
            long satisfiedRuleCount,
            double averageRuleEvaluationTimeMillis,
            double averagePredictionConfidence
    ) {
    }
}
