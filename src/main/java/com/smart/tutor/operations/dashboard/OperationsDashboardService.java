package com.smart.tutor.operations.dashboard;

import com.smart.tutor.operations.alerts.AlertHistory;
import com.smart.tutor.operations.audit.AuditRecordFilter;
import com.smart.tutor.operations.audit.AuditService;
import com.smart.tutor.operations.health.HealthReportService;
import com.smart.tutor.operations.metrics.MetricAggregatorService;
import com.smart.tutor.operations.monitoring.ApplicationMonitor;
import com.smart.tutor.operations.performance.PerformanceReportService;
import org.springframework.stereotype.Component;

import java.time.Instant;

@Component
public class OperationsDashboardService {

    private final ApplicationMonitor applicationMonitor;
    private final HealthReportService healthReportService;
    private final MetricAggregatorService metricAggregatorService;
    private final PerformanceReportService performanceReportService;
    private final AlertHistory alertHistory;
    private final AuditService auditService;

    public OperationsDashboardService(ApplicationMonitor applicationMonitor,
                                       HealthReportService healthReportService,
                                       MetricAggregatorService metricAggregatorService,
                                       PerformanceReportService performanceReportService,
                                       AlertHistory alertHistory,
                                       AuditService auditService) {
        this.applicationMonitor = applicationMonitor;
        this.healthReportService = healthReportService;
        this.metricAggregatorService = metricAggregatorService;
        this.performanceReportService = performanceReportService;
        this.alertHistory = alertHistory;
        this.auditService = auditService;
    }

    public OperationsDashboardResponse buildDashboard() {
        return new OperationsDashboardResponse(
                applicationMonitor.status(),
                healthReportService.buildSummary(),
                metricAggregatorService.aggregate(),
                performanceReportService.buildReport(),
                alertHistory.recent(),
                auditService.query(new AuditRecordFilter(null, null, null)).size(),
                Instant.now());
    }
}
