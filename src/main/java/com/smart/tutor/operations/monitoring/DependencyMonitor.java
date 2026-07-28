package com.smart.tutor.operations.monitoring;

import com.smart.tutor.integration.dto.HealthResponse;
import com.smart.tutor.integration.health.DependencyHealthService;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class DependencyMonitor {

    private final DependencyHealthService dependencyHealthService;

    public DependencyMonitor(DependencyHealthService dependencyHealthService) {
        this.dependencyHealthService = dependencyHealthService;
    }

    public Map<String, HealthResponse> dependencyStatus() {
        return dependencyHealthService.checkAll();
    }
}
