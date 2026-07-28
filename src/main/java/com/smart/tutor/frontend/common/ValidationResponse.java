package com.smart.tutor.frontend.common;

import java.time.LocalDateTime;
import java.util.Map;

public record ValidationResponse(boolean success, String message, Map<String, String> fieldErrors,
                                  LocalDateTime timestamp) {

    public ValidationResponse {
        fieldErrors = fieldErrors == null ? Map.of() : Map.copyOf(fieldErrors);
    }

    public static ValidationResponse of(Map<String, String> fieldErrors) {
        return new ValidationResponse(false, "Validation failed", fieldErrors, LocalDateTime.now());
    }
}
