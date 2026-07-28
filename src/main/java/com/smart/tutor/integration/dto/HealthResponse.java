package com.smart.tutor.integration.dto;

import java.time.Instant;
import java.util.Map;

public record HealthResponse(
        String status,
        Map<String, String> details,
        Instant checkedAt) {

    public static HealthResponse up(String detailKey, String detailValue) {
        return new HealthResponse("UP", Map.of(detailKey, detailValue), Instant.now());
    }

    public static HealthResponse down(String detailKey, String detailValue) {
        return new HealthResponse("DOWN", Map.of(detailKey, detailValue), Instant.now());
    }
}
