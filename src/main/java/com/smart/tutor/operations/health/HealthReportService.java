package com.smart.tutor.operations.health;

import org.springframework.stereotype.Component;

@Component
public class HealthReportService {

    private final OperationsHealthAggregator operationsHealthAggregator;
    private final DefaultReadinessCheck defaultReadinessCheck;
    private final DefaultLivenessCheck defaultLivenessCheck;

    public HealthReportService(OperationsHealthAggregator operationsHealthAggregator,
                                DefaultReadinessCheck defaultReadinessCheck,
                                DefaultLivenessCheck defaultLivenessCheck) {
        this.operationsHealthAggregator = operationsHealthAggregator;
        this.defaultReadinessCheck = defaultReadinessCheck;
        this.defaultLivenessCheck = defaultLivenessCheck;
    }

    public HealthSummary buildSummary() {
        return operationsHealthAggregator.summarize();
    }

    public boolean ready() {
        return defaultReadinessCheck.isReady();
    }

    public boolean alive() {
        return defaultLivenessCheck.isAlive();
    }
}
