package com.smart.tutor.operations.metrics;

import org.springframework.stereotype.Component;

import java.lang.management.ManagementFactory;
import java.lang.management.OperatingSystemMXBean;

@Component
public class CpuMetricsCollector {

    public CpuMetricsSnapshot collect() {
        OperatingSystemMXBean osBean = ManagementFactory.getOperatingSystemMXBean();
        double systemLoadAverage = osBean.getSystemLoadAverage();
        int availableProcessors = osBean.getAvailableProcessors();
        return new CpuMetricsSnapshot(systemLoadAverage, availableProcessors);
    }
}
