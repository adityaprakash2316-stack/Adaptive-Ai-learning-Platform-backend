package com.smart.tutor.operations.controller;

import com.smart.tutor.operations.alerts.AlertEvent;
import com.smart.tutor.operations.alerts.AlertHistory;
import com.smart.tutor.operations.audit.AuditRecord;
import com.smart.tutor.operations.audit.AuditRecordFilter;
import com.smart.tutor.operations.audit.AuditService;
import com.smart.tutor.operations.dashboard.OperationsDashboardResponse;
import com.smart.tutor.operations.dashboard.OperationsDashboardService;
import com.smart.tutor.operations.diagnostics.DiagnosticService;
import com.smart.tutor.operations.diagnostics.DiagnosticSnapshot;
import com.smart.tutor.operations.diagnostics.ThreadDumpService;
import com.smart.tutor.operations.health.HealthReportService;
import com.smart.tutor.operations.health.HealthSummary;
import com.smart.tutor.operations.metrics.MetricAggregatorService;
import com.smart.tutor.operations.metrics.MetricSnapshot;
import com.smart.tutor.operations.monitoring.ApplicationMonitor;
import com.smart.tutor.operations.monitoring.ApplicationStatus;
import com.smart.tutor.operations.observability.ObservabilityService;
import com.smart.tutor.operations.observability.ObservabilitySnapshot;
import com.smart.tutor.operations.performance.PerformanceReport;
import com.smart.tutor.operations.performance.PerformanceReportService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/operations")
public class OperationsController {

    private final ApplicationMonitor applicationMonitor;
    private final HealthReportService healthReportService;
    private final MetricAggregatorService metricAggregatorService;
    private final PerformanceReportService performanceReportService;
    private final AuditService auditService;
    private final AlertHistory alertHistory;
    private final DiagnosticService diagnosticService;
    private final ThreadDumpService threadDumpService;
    private final ObservabilityService observabilityService;
    private final OperationsDashboardService operationsDashboardService;

    public OperationsController(ApplicationMonitor applicationMonitor,
                                 HealthReportService healthReportService,
                                 MetricAggregatorService metricAggregatorService,
                                 PerformanceReportService performanceReportService,
                                 AuditService auditService,
                                 AlertHistory alertHistory,
                                 DiagnosticService diagnosticService,
                                 ThreadDumpService threadDumpService,
                                 ObservabilityService observabilityService,
                                 OperationsDashboardService operationsDashboardService) {
        this.applicationMonitor = applicationMonitor;
        this.healthReportService = healthReportService;
        this.metricAggregatorService = metricAggregatorService;
        this.performanceReportService = performanceReportService;
        this.auditService = auditService;
        this.alertHistory = alertHistory;
        this.diagnosticService = diagnosticService;
        this.threadDumpService = threadDumpService;
        this.observabilityService = observabilityService;
        this.operationsDashboardService = operationsDashboardService;
    }

    @GetMapping("/status")
    public ResponseEntity<ApplicationStatus> status() {
        return ResponseEntity.ok(applicationMonitor.status());
    }

    @GetMapping("/health")
    public ResponseEntity<HealthSummary> health() {
        return ResponseEntity.ok(healthReportService.buildSummary());
    }

    @GetMapping("/health/readiness")
    public ResponseEntity<Map<String, Boolean>> readiness() {
        return ResponseEntity.ok(Map.of("ready", healthReportService.ready()));
    }

    @GetMapping("/health/liveness")
    public ResponseEntity<Map<String, Boolean>> liveness() {
        return ResponseEntity.ok(Map.of("alive", healthReportService.alive()));
    }

    @GetMapping("/metrics")
    public ResponseEntity<MetricSnapshot> metrics() {
        return ResponseEntity.ok(metricAggregatorService.aggregate());
    }

    @GetMapping("/performance")
    public ResponseEntity<PerformanceReport> performance() {
        return ResponseEntity.ok(performanceReportService.buildReport());
    }

    @GetMapping("/audit")
    public ResponseEntity<List<AuditRecord>> audit(@RequestParam(required = false) String actor,
                                                     @RequestParam(required = false) String action,
                                                     @RequestParam(required = false) String targetType) {
        return ResponseEntity.ok(auditService.query(new AuditRecordFilter(actor, action, targetType)));
    }

    @GetMapping("/alerts")
    public ResponseEntity<List<AlertEvent>> alerts() {
        return ResponseEntity.ok(alertHistory.recent());
    }

    @GetMapping("/diagnostics")
    public ResponseEntity<DiagnosticSnapshot> diagnostics() {
        return ResponseEntity.ok(diagnosticService.captureSnapshot());
    }

    @GetMapping("/diagnostics/thread-dump")
    public ResponseEntity<String> threadDump() {
        return ResponseEntity.ok(threadDumpService.captureDump());
    }

    @GetMapping("/observability")
    public ResponseEntity<ObservabilitySnapshot> observability() {
        return ResponseEntity.ok(observabilityService.captureSnapshot());
    }

    @GetMapping("/dashboard")
    public ResponseEntity<OperationsDashboardResponse> dashboard() {
        return ResponseEntity.ok(operationsDashboardService.buildDashboard());
    }
}
