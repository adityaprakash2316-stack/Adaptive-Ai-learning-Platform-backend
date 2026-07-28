package com.smart.tutor.integration.gateway.dto;

import java.time.Instant;

public record UnifiedApiResponse<T>(
        boolean success,
        T data,
        String errorCode,
        String errorMessage,
        String correlationId,
        Instant timestamp) {

    public static <T> UnifiedApiResponse<T> success(T data, String correlationId) {
        return new UnifiedApiResponse<>(true, data, null, null, correlationId, Instant.now());
    }

    public static <T> UnifiedApiResponse<T> error(String errorCode, String errorMessage, String correlationId) {
        return new UnifiedApiResponse<>(false, null, errorCode, errorMessage, correlationId, Instant.now());
    }
}
