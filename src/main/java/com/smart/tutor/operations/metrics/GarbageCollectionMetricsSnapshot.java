package com.smart.tutor.operations.metrics;

public record GarbageCollectionMetricsSnapshot(
        long totalCollectionCount,
        long totalCollectionTimeMs) {
}
