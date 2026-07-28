package com.smart.tutor.integration.dto;

import java.time.Instant;

public record ErrorResponse(
        String code,
        String message,
        Instant timestamp,
        String correlationId) {

    public static ErrorResponse of(String code, String message, String correlationId) {
        return new ErrorResponse(code, message, Instant.now(), correlationId);
    }
}
