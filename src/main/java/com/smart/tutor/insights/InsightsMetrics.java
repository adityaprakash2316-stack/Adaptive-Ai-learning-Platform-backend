package com.smart.tutor.insights;

import org.springframework.stereotype.Component;

import java.util.concurrent.atomic.LongAdder;

@Component
public class InsightsMetrics {

    private final LongAdder reportsGenerated = new LongAdder();
    private final LongAdder cacheHits = new LongAdder();
    private final LongAdder cacheMisses = new LongAdder();
    private final LongAdder failures = new LongAdder();
    private final LongAdder exportsGenerated = new LongAdder();

    public void recordReportGenerated() {
        reportsGenerated.increment();
    }

    public void recordCacheHit() {
        cacheHits.increment();
    }

    public void recordCacheMiss() {
        cacheMisses.increment();
    }

    public void recordFailure() {
        failures.increment();
    }

    public void recordExport() {
        exportsGenerated.increment();
    }

    public InsightsMetricsSnapshot snapshot() {
        return new InsightsMetricsSnapshot(reportsGenerated.sum(), cacheHits.sum(), cacheMisses.sum(),
                failures.sum(), exportsGenerated.sum());
    }

    public record InsightsMetricsSnapshot(long totalReportsGenerated, long cacheHits, long cacheMisses,
                                           long totalFailures, long totalExports) {
    }
}
