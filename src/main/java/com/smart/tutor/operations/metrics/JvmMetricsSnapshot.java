package com.smart.tutor.operations.metrics;

public record JvmMetricsSnapshot(
        MemoryMetricsSnapshot memory,
        CpuMetricsSnapshot cpu,
        ThreadMetricsSnapshot threads,
        GarbageCollectionMetricsSnapshot garbageCollection) {
}
