package com.smart.tutor.operations.metrics;

import java.time.Instant;
import java.util.Map;

public record MetricSnapshot(
        JvmMetricsSnapshot jvm,
        Map<String, Integer> cacheSizes,
        Instant capturedAt) {
}
