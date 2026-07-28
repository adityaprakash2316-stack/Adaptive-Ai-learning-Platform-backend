package com.smart.tutor.operations.metrics;

import org.springframework.stereotype.Component;

@Component
public class MemoryMetricsCollector {

    public MemoryMetricsSnapshot collect() {
        Runtime runtime = Runtime.getRuntime();
        long total = runtime.totalMemory();
        long free = runtime.freeMemory();
        long max = runtime.maxMemory();
        return new MemoryMetricsSnapshot(total, free, total - free, max);
    }
}
