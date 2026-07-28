package com.smart.tutor.operations.maintenance;

import com.smart.tutor.integration.health.DependencyHealthService;
import org.springframework.stereotype.Component;

@Component
public class HealthRefreshTask implements MaintenanceTask {

    private final DependencyHealthService dependencyHealthService;

    public HealthRefreshTask(DependencyHealthService dependencyHealthService) {
        this.dependencyHealthService = dependencyHealthService;
    }

    @Override
    public String name() {
        return "health-refresh-task";
    }

    @Override
    public void execute() {
        dependencyHealthService.checkAll();
    }
}
