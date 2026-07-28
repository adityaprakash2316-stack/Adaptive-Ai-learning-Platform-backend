package com.smart.tutor.operations.metrics;

public record CpuMetricsSnapshot(
        double systemLoadAverage,
        int availableProcessors) {
}
