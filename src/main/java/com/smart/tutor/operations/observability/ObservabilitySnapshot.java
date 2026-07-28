package com.smart.tutor.operations.observability;

import com.smart.tutor.operations.health.HealthSummary;
import com.smart.tutor.operations.metrics.MetricSnapshot;
import com.smart.tutor.operations.monitoring.ApplicationStatus;
import com.smart.tutor.operations.performance.PerformanceReport;

import java.time.Instant;

public record ObservabilitySnapshot(
        ApplicationStatus applicationStatus,
        HealthSummary healthSummary,
        MetricSnapshot metricSnapshot,
        PerformanceReport performanceReport,
        Instant capturedAt) {
}
