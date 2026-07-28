package com.smart.tutor.integration.monitoring;

import java.time.Instant;
import java.util.Map;

public record ApplicationMetricsSnapshot(
        Map<String, Double> counters,
        Instant capturedAt) {
}
