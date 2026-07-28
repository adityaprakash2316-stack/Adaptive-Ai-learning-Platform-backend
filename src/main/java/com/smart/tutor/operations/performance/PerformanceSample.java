package com.smart.tutor.operations.performance;

import java.time.Instant;

public record PerformanceSample(
        String category,
        String operation,
        long durationMs,
        boolean success,
        Instant recordedAt) {
}
