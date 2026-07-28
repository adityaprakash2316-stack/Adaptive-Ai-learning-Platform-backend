package com.smart.tutor.integration.health;

import com.smart.tutor.integration.dto.HealthResponse;
import org.springframework.boot.actuate.health.Health;
import org.springframework.boot.actuate.health.HealthIndicator;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class HealthAggregator implements HealthIndicator {

    private final DependencyHealthService dependencyHealthService;

    public HealthAggregator(DependencyHealthService dependencyHealthService) {
        this.dependencyHealthService = dependencyHealthService;
    }

    @Override
    public Health health() {
        Map<String, HealthResponse> dependencies = dependencyHealthService.checkAll();
        boolean allUp = dependencies.values().stream().allMatch(response -> "UP".equals(response.status()));
        Health.Builder builder = allUp ? Health.up() : Health.down();
        dependencies.forEach((serviceId, response) -> builder.withDetail(serviceId, response.status()));
        return builder.build();
    }
}
