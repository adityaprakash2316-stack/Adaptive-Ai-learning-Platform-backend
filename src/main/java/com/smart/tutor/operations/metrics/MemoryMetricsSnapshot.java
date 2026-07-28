package com.smart.tutor.operations.metrics;

public record MemoryMetricsSnapshot(
        long totalBytes,
        long freeBytes,
        long usedBytes,
        long maxBytes) {
}
