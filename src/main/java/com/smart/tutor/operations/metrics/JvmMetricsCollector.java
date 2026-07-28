package com.smart.tutor.operations.metrics;

import org.springframework.stereotype.Component;

@Component
public class JvmMetricsCollector {

    private final MemoryMetricsCollector memoryMetricsCollector;
    private final CpuMetricsCollector cpuMetricsCollector;
    private final ThreadMetricsCollector threadMetricsCollector;
    private final GarbageCollectionMetricsCollector garbageCollectionMetricsCollector;

    public JvmMetricsCollector(MemoryMetricsCollector memoryMetricsCollector,
                                CpuMetricsCollector cpuMetricsCollector,
                                ThreadMetricsCollector threadMetricsCollector,
                                GarbageCollectionMetricsCollector garbageCollectionMetricsCollector) {
        this.memoryMetricsCollector = memoryMetricsCollector;
        this.cpuMetricsCollector = cpuMetricsCollector;
        this.threadMetricsCollector = threadMetricsCollector;
        this.garbageCollectionMetricsCollector = garbageCollectionMetricsCollector;
    }

    public JvmMetricsSnapshot collect() {
        return new JvmMetricsSnapshot(
                memoryMetricsCollector.collect(),
                cpuMetricsCollector.collect(),
                threadMetricsCollector.collect(),
                garbageCollectionMetricsCollector.collect());
    }
}
