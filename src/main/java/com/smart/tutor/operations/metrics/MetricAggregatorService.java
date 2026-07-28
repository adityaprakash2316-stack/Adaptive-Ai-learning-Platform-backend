package com.smart.tutor.operations.metrics;

import org.springframework.stereotype.Component;

import java.time.Instant;

@Component
public class MetricAggregatorService {

    private final JvmMetricsCollector jvmMetricsCollector;
    private final CacheMetricsCollector cacheMetricsCollector;

    public MetricAggregatorService(JvmMetricsCollector jvmMetricsCollector, CacheMetricsCollector cacheMetricsCollector) {
        this.jvmMetricsCollector = jvmMetricsCollector;
        this.cacheMetricsCollector = cacheMetricsCollector;
    }

    public MetricSnapshot aggregate() {
        return new MetricSnapshot(jvmMetricsCollector.collect(), cacheMetricsCollector.cacheSizes(), Instant.now());
    }
}
