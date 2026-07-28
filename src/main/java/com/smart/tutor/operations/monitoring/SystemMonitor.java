package com.smart.tutor.operations.monitoring;

import com.smart.tutor.operations.metrics.JvmMetricsCollector;
import com.smart.tutor.operations.metrics.JvmMetricsSnapshot;
import org.springframework.stereotype.Component;

@Component
public class SystemMonitor {

    private final JvmMetricsCollector jvmMetricsCollector;

    public SystemMonitor(JvmMetricsCollector jvmMetricsCollector) {
        this.jvmMetricsCollector = jvmMetricsCollector;
    }

    public JvmMetricsSnapshot systemSnapshot() {
        return jvmMetricsCollector.collect();
    }
}
