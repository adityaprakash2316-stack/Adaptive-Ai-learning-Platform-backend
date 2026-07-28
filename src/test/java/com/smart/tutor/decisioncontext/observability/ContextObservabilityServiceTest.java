package com.smart.tutor.decisioncontext.observability;

import com.smart.tutor.decisioncontext.DecisionContext;
import com.smart.tutor.decisioncontext.DecisionContextCache;
import com.smart.tutor.decisioncontext.DecisionContextFactory;
import com.smart.tutor.decisioncontext.DecisionContextMetrics;
import com.smart.tutor.decisioncontext.RawMaterials;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class ContextObservabilityServiceTest {

    private final DecisionContextFactory factory = new DecisionContextFactory();

    private DecisionContext dummyContext() {
        RawMaterials raw = new RawMaterials(1L, null, null, null, null, null, null, null, null,
                Map.of("hintUsage", 0.2), null);
        return factory.create(raw);
    }

    @Test
    void reportWithNoActivityReturnsZeroedAverages() {
        ContextObservabilityService service = new ContextObservabilityService(new DecisionContextMetrics(), new DecisionContextCache(10));
        ContextMetricsReport report = service.report();
        assertEquals(0.0, report.averagePolicyEvaluationTimeMillis(), 1e-9);
        assertEquals(0.0, report.averageSnapshotCreationTimeMillis(), 1e-9);
        assertEquals(0.0, report.averageContextSizeBytes(), 1e-9);
        assertEquals(0L, report.contextFailureCount());
        assertEquals(0.0, report.cacheHitRatio(), 1e-9);
    }

    @Test
    void recordPolicyEvaluationAveragesAcrossCalls() {
        ContextObservabilityService service = new ContextObservabilityService(new DecisionContextMetrics(), new DecisionContextCache(10));
        service.recordPolicyEvaluation(1_000_000L); // 1ms
        service.recordPolicyEvaluation(3_000_000L); // 3ms
        assertEquals(2.0, service.report().averagePolicyEvaluationTimeMillis(), 1e-6);
    }

    @Test
    void recordSnapshotCreationTracksAverageMillis() {
        ContextObservabilityService service = new ContextObservabilityService(new DecisionContextMetrics(), new DecisionContextCache(10));
        service.recordSnapshotCreation(2_000_000L);
        assertEquals(2.0, service.report().averageSnapshotCreationTimeMillis(), 1e-6);
    }

    @Test
    void recordContextSizeReflectsFeatureCount() {
        ContextObservabilityService service = new ContextObservabilityService(new DecisionContextMetrics(), new DecisionContextCache(10));
        service.recordContextSize(dummyContext());
        // 256 base + 1 feature * 16 = 272
        assertEquals(272.0, service.report().averageContextSizeBytes(), 1e-9);
    }

    @Test
    void healthScoreDistributionBucketsIntoCorrectRange() {
        ContextObservabilityService service = new ContextObservabilityService(new DecisionContextMetrics(), new DecisionContextCache(10));
        service.recordHealthScore(0.1);
        service.recordHealthScore(0.75);
        service.recordHealthScore(1.0);
        Map<String, Long> distribution = service.report().healthScoreDistribution();
        assertEquals(1L, distribution.get("0.0-0.2"));
        assertEquals(1L, distribution.get("0.6-0.8"));
        assertEquals(1L, distribution.get("0.8-1.0"));
    }

    @Test
    void recordFailureIncrementsFailureCount() {
        ContextObservabilityService service = new ContextObservabilityService(new DecisionContextMetrics(), new DecisionContextCache(10));
        service.recordFailure();
        service.recordFailure();
        assertEquals(2L, service.report().contextFailureCount());
    }

    @Test
    void cacheHitRatioReflectsUnderlyingCacheStats() {
        DecisionContextCache cache = new DecisionContextCache(10);
        String key = cache.buildKey(1L, 2L, "req-1");
        cache.put(key, dummyContext());
        cache.get(key);  // hit
        cache.get("missing"); // miss
        ContextObservabilityService service = new ContextObservabilityService(new DecisionContextMetrics(), cache);
        assertEquals(0.5, service.report().cacheHitRatio(), 1e-9);
    }
}
