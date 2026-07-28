package com.smart.tutor.operations.metrics;

public record ThreadMetricsSnapshot(
        int liveThreadCount,
        int peakThreadCount,
        int daemonThreadCount) {
}
