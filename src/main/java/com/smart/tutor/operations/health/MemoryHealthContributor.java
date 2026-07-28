package com.smart.tutor.operations.health;

import com.smart.tutor.integration.dto.HealthResponse;
import com.smart.tutor.operations.metrics.MemoryMetricsCollector;
import com.smart.tutor.operations.metrics.MemoryMetricsSnapshot;
import org.springframework.stereotype.Component;

@Component
public class MemoryHealthContributor implements HealthContributor {

    private static final double WARNING_USAGE_RATIO = 0.9;

    private final MemoryMetricsCollector memoryMetricsCollector;

    public MemoryHealthContributor(MemoryMetricsCollector memoryMetricsCollector) {
        this.memoryMetricsCollector = memoryMetricsCollector;
    }

    @Override
    public String name() {
        return "memory";
    }

    @Override
    public HealthResponse check() {
        MemoryMetricsSnapshot snapshot = memoryMetricsCollector.collect();
        double usageRatio = snapshot.maxBytes() == 0 ? 0 : (double) snapshot.usedBytes() / snapshot.maxBytes();
        return usageRatio >= WARNING_USAGE_RATIO
                ? HealthResponse.down("usageRatio", String.valueOf(usageRatio))
                : HealthResponse.up("usageRatio", String.valueOf(usageRatio));
    }
}
