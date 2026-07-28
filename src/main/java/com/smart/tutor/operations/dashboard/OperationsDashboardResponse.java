package com.smart.tutor.operations.dashboard;

import com.smart.tutor.operations.alerts.AlertEvent;
import com.smart.tutor.operations.health.HealthSummary;
import com.smart.tutor.operations.metrics.MetricSnapshot;
import com.smart.tutor.operations.monitoring.ApplicationStatus;
import com.smart.tutor.operations.performance.PerformanceReport;

import java.time.Instant;
import java.util.List;

public record OperationsDashboardResponse(
        ApplicationStatus applicationStatus,
        HealthSummary healthSummary,
        MetricSnapshot metricSnapshot,
        PerformanceReport performanceReport,
        List<AlertEvent> recentAlerts,
        long auditRecordCount,
        Instant generatedAt) {
}
