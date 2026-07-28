package com.smart.tutor.integration.gateway.dto;

public record GatewayResponse(
        int statusCode,
        Object body,
        boolean success,
        String correlationId) {
}
