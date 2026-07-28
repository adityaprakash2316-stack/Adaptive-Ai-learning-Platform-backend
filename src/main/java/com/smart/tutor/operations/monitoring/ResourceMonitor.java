package com.smart.tutor.operations.monitoring;

import com.smart.tutor.operations.metrics.CpuMetricsCollector;
import com.smart.tutor.operations.metrics.MemoryMetricsCollector;
import org.springframework.stereotype.Component;

@Component
public class ResourceMonitor {

    private final MemoryMetricsCollector memoryMetricsCollector;
    private final CpuMetricsCollector cpuMetricsCollector;

    public ResourceMonitor(MemoryMetricsCollector memoryMetricsCollector, CpuMetricsCollector cpuMetricsCollector) {
        this.memoryMetricsCollector = memoryMetricsCollector;
        this.cpuMetricsCollector = cpuMetricsCollector;
    }

    public ResourceStatus status() {
        return new ResourceStatus(memoryMetricsCollector.collect(), cpuMetricsCollector.collect());
    }
}
