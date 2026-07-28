package com.smart.tutor.operations.health;

import com.smart.tutor.integration.dto.HealthResponse;
import org.springframework.boot.actuate.health.Health;
import org.springframework.boot.actuate.health.HealthIndicator;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Component
public class OperationsHealthAggregator implements HealthIndicator {

    private final List<HealthContributor> healthContributors;

    public OperationsHealthAggregator(List<HealthContributor> healthContributors) {
        this.healthContributors = healthContributors;
    }

    public HealthSummary summarize() {
        Map<String, HealthResponse> results = new LinkedHashMap<>();
        for (HealthContributor contributor : healthContributors) {
            results.put(contributor.name(), contributor.check());
        }
        boolean allUp = results.values().stream().allMatch(response -> "UP".equals(response.status()));
        return new HealthSummary(allUp ? "UP" : "DOWN", results, Instant.now());
    }

    @Override
    public Health health() {
        HealthSummary summary = summarize();
        Health.Builder builder = "UP".equals(summary.overallStatus()) ? Health.up() : Health.down();
        summary.contributors().forEach((name, response) -> builder.withDetail(name, response.status()));
        return builder.build();
    }
}
