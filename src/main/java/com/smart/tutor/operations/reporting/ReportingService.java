package com.smart.tutor.operations.reporting;

import com.smart.tutor.operations.audit.AuditRecordFilter;
import com.smart.tutor.operations.audit.AuditService;
import com.smart.tutor.operations.health.HealthReportService;
import com.smart.tutor.operations.metrics.MetricAggregatorService;
import com.smart.tutor.operations.monitoring.ApplicationMonitor;
import com.smart.tutor.operations.monitoring.ResourceMonitor;
import org.springframework.stereotype.Component;

import java.time.Instant;

@Component
public class ReportingService {

    private final ApplicationMonitor applicationMonitor;
    private final ResourceMonitor resourceMonitor;
    private final HealthReportService healthReportService;
    private final MetricAggregatorService metricAggregatorService;
    private final AuditService auditService;

    public ReportingService(ApplicationMonitor applicationMonitor,
                             ResourceMonitor resourceMonitor,
                             HealthReportService healthReportService,
                             MetricAggregatorService metricAggregatorService,
                             AuditService auditService) {
        this.applicationMonitor = applicationMonitor;
        this.resourceMonitor = resourceMonitor;
        this.healthReportService = healthReportService;
        this.metricAggregatorService = metricAggregatorService;
        this.auditService = auditService;
    }

    public SystemStatusReport buildSystemStatusReport() {
        return new SystemStatusReport(
                applicationMonitor.status(),
                resourceMonitor.status(),
                healthReportService.buildSummary().overallStatus(),
                Instant.now());
    }

    public MetricReport buildMetricReport() {
        return new MetricReport(metricAggregatorService.aggregate(), Instant.now());
    }

    public AuditReport buildAuditReport() {
        var records = auditService.query(new AuditRecordFilter(null, null, null));
        return new AuditReport(records, records.size(), Instant.now());
    }
}
