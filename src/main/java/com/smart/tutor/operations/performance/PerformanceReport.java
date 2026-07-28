package com.smart.tutor.operations.performance;

import java.time.Instant;
import java.util.Map;

public record PerformanceReport(
        Map<String, Double> averageDurationByCategory,
        long slowSampleCount,
        long totalSampleCount,
        Instant generatedAt) {
}
