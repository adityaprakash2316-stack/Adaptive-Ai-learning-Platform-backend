package com.smart.tutor.integration.dto;

import java.util.Map;

public record IntegrationResponse<T>(
        int statusCode,
        Map<String, String> headers,
        T body,
        boolean success,
        String correlationId) {

    public static <T> IntegrationResponse<T> success(int statusCode, T body, String correlationId) {
        return new IntegrationResponse<>(statusCode, Map.of(), body, true, correlationId);
    }

    public static <T> IntegrationResponse<T> failure(int statusCode, T body, String correlationId) {
        return new IntegrationResponse<>(statusCode, Map.of(), body, false, correlationId);
    }
}
