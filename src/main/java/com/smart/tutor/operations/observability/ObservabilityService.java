package com.smart.tutor.operations.observability;

import com.smart.tutor.operations.health.HealthReportService;
import com.smart.tutor.operations.metrics.MetricAggregatorService;
import com.smart.tutor.operations.monitoring.ApplicationMonitor;
import com.smart.tutor.operations.performance.PerformanceReportService;
import org.springframework.stereotype.Component;

import java.time.Instant;

@Component
public class ObservabilityService {

    private final ApplicationMonitor applicationMonitor;
    private final HealthReportService healthReportService;
    private final MetricAggregatorService metricAggregatorService;
    private final PerformanceReportService performanceReportService;

    public ObservabilityService(ApplicationMonitor applicationMonitor,
                                 HealthReportService healthReportService,
                                 MetricAggregatorService metricAggregatorService,
                                 PerformanceReportService performanceReportService) {
        this.applicationMonitor = applicationMonitor;
        this.healthReportService = healthReportService;
        this.metricAggregatorService = metricAggregatorService;
        this.performanceReportService = performanceReportService;
    }

    public ObservabilitySnapshot captureSnapshot() {
        return new ObservabilitySnapshot(
                applicationMonitor.status(),
                healthReportService.buildSummary(),
                metricAggregatorService.aggregate(),
                performanceReportService.buildReport(),
                Instant.now());
    }
}
