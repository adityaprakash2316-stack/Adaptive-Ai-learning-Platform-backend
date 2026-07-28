package com.smart.tutor.integration.monitoring;

import org.springframework.stereotype.Component;

@Component
public class IntegrationMetricsService {

    private final ApplicationMetricsService applicationMetricsService;

    public IntegrationMetricsService(ApplicationMetricsService applicationMetricsService) {
        this.applicationMetricsService = applicationMetricsService;
    }

    public ApplicationMetricsSnapshot currentSnapshot() {
        return applicationMetricsService.snapshot();
    }
}
