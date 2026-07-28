package com.smart.tutor.decisioncontext.observability;

import com.smart.tutor.decisioncontext.DecisionContext;
import com.smart.tutor.decisioncontext.DecisionContextCache;
import com.smart.tutor.decisioncontext.DecisionContextMetrics;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.atomic.DoubleAdder;
import java.util.concurrent.atomic.LongAdder;

/**
 * Context Observability Service (Chapter 9A production hardening).
 *
 * Extends the existing {@link DecisionContextMetrics} with the
 * remaining signals the chapter brief's Context Observability section
 * asks for: Policy Evaluation Time, Cache Hit Ratio, Snapshot Creation
 * Time, Average Context Size, Health Score Distribution, and Context
 * Failure Count. Kept as its own class rather than added onto
 * DecisionContextMetrics directly -- that class is a completed,
 * independently-tested module (chapter brief: "Do NOT rewrite completed
 * modules"), and every new signal here comes from a collaborator
 * (DecisionContextCache, ContextHealthService, SnapshotService,
 * DecisionContextPipeline) that DecisionContextMetrics itself has no
 * reason to depend on.
 *
 * Same LongAdder/DoubleAdder-based, write-heavy/read-rarely design as
 * DecisionContextMetrics, for the same reason (see that class's javadoc).
 */
@Service
public class ContextObservabilityService {

    private static final double[] BUCKET_UPPER_BOUNDS = {0.2, 0.4, 0.6, 0.8, 1.0};
    private static final String[] BUCKET_LABELS = {"0.0-0.2", "0.2-0.4", "0.4-0.6", "0.6-0.8", "0.8-1.0"};

    private final DecisionContextMetrics coreMetrics;
    private final DecisionContextCache cache;

    private final LongAdder policyEvaluationCount = new LongAdder();
    private final LongAdder totalPolicyEvaluationTimeNanos = new LongAdder();

    private final LongAdder snapshotCount = new LongAdder();
    private final LongAdder totalSnapshotTimeNanos = new LongAdder();

    private final LongAdder contextSizeSampleCount = new LongAdder();
    private final DoubleAdder totalContextSizeBytes = new DoubleAdder();

    private final LongAdder[] healthScoreBuckets = new LongAdder[BUCKET_LABELS.length];

    private final LongAdder failureCount = new LongAdder();

    public ContextObservabilityService(DecisionContextMetrics coreMetrics, DecisionContextCache cache) {
        this.coreMetrics = coreMetrics;
        this.cache = cache;
        for (int i = 0; i < healthScoreBuckets.length; i++) {
            healthScoreBuckets[i] = new LongAdder();
        }
    }

    public void recordPolicyEvaluation(long nanos) {
        policyEvaluationCount.increment();
        totalPolicyEvaluationTimeNanos.add(nanos);
    }

    public void recordSnapshotCreation(long nanos) {
        snapshotCount.increment();
        totalSnapshotTimeNanos.add(nanos);
    }

    /** Approximate size: feature vector entries (~16 bytes each: 8 for key overhead, 8 for the
     * double) plus behavior timeline entries (~64 bytes each, a rough estimate for a TimelineDTO)
     * plus a fixed ~256-byte base for the rest of the object graph. A true byte count would
     * require serializing the whole context on every build, which is far more overhead than an
     * observability signal should ever add to the hot path -- this stays a cheap, order-of-
     * magnitude estimate on purpose. */
    public void recordContextSize(DecisionContext context) {
        int featureCount = context.getFeatureSummary() == null ? 0 : context.getFeatureSummary().size();
        int timelineCount = context.getBehaviorTimeline() == null ? 0 : context.getBehaviorTimeline().size();
        double estimatedBytes = 256.0 + (featureCount * 16.0) + (timelineCount * 64.0);
        contextSizeSampleCount.increment();
        totalContextSizeBytes.add(estimatedBytes);
    }

    public void recordHealthScore(double overallScore) {
        for (int i = 0; i < BUCKET_UPPER_BOUNDS.length; i++) {
            if (overallScore <= BUCKET_UPPER_BOUNDS[i] || i == BUCKET_UPPER_BOUNDS.length - 1) {
                healthScoreBuckets[i].increment();
                return;
            }
        }
    }

    public void recordFailure() {
        failureCount.increment();
    }

    public ContextMetricsReport report() {
        long policyEvals = policyEvaluationCount.sum();
        long snapshots = snapshotCount.sum();
        long sizeSamples = contextSizeSampleCount.sum();

        double avgPolicyEvalMillis = policyEvals == 0 ? 0.0 : nanosToMillis(totalPolicyEvaluationTimeNanos.sum()) / policyEvals;
        double avgSnapshotMillis = snapshots == 0 ? 0.0 : nanosToMillis(totalSnapshotTimeNanos.sum()) / snapshots;
        double avgContextSizeBytes = sizeSamples == 0 ? 0.0 : totalContextSizeBytes.sum() / sizeSamples;

        Map<String, Long> distribution = new LinkedHashMap<>();
        for (int i = 0; i < BUCKET_LABELS.length; i++) {
            distribution.put(BUCKET_LABELS[i], healthScoreBuckets[i].sum());
        }

        return new ContextMetricsReport(coreMetrics.snapshot(), avgPolicyEvalMillis, cache.stats().hitRate(),
                avgSnapshotMillis, avgContextSizeBytes, Map.copyOf(distribution), failureCount.sum());
    }

    private double nanosToMillis(long nanos) {
        return nanos / 1_000_000.0;
    }
}
