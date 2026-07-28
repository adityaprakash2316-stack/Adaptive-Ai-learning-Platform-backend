package com.smart.tutor.operations.maintenance;

import com.smart.tutor.operations.metrics.MetricAggregatorService;
import org.springframework.stereotype.Component;

@Component
public class MetricRefreshTask implements MaintenanceTask {

    private final MetricAggregatorService metricAggregatorService;

    public MetricRefreshTask(MetricAggregatorService metricAggregatorService) {
        this.metricAggregatorService = metricAggregatorService;
    }

    @Override
    public String name() {
        return "metric-refresh-task";
    }

    @Override
    public void execute() {
        metricAggregatorService.aggregate();
    }
}
