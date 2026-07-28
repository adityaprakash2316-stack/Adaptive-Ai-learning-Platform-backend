package com.smart.tutor.operations.monitoring;

import com.smart.tutor.operations.metrics.CpuMetricsSnapshot;
import com.smart.tutor.operations.metrics.MemoryMetricsSnapshot;

public record ResourceStatus(
        MemoryMetricsSnapshot memory,
        CpuMetricsSnapshot cpu) {
}
