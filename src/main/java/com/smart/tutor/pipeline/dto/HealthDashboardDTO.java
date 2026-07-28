package com.smart.tutor.pipeline.dto;

import java.time.Instant;

public record HealthDashboardDTO(
        boolean mlBackendHealthy,
        Instant checkedAt) {
}
