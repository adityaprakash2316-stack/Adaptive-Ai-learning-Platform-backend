package com.smart.tutor.operations.health;

import com.smart.tutor.integration.dto.HealthResponse;

import java.time.Instant;
import java.util.Map;

public record HealthSummary(
        String overallStatus,
        Map<String, HealthResponse> contributors,
        Instant generatedAt) {
}
