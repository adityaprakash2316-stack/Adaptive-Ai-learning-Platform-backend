package com.smart.tutor.frontend.common;

import java.time.LocalDateTime;

/**
 * Standard response envelope for every {@code /api/frontend/**} endpoint. Wraps a single payload
 * of type {@code T} with a success flag, an optional human-readable message, and a timestamp, so
 * the React frontend has exactly one shape to unwrap regardless of which controller answered.
 */
public record ApiResponse<T>(boolean success, T data, String message, LocalDateTime timestamp) {

    public static <T> ApiResponse<T> ok(T data) {
        return new ApiResponse<>(true, data, null, LocalDateTime.now());
    }

    public static <T> ApiResponse<T> ok(T data, String message) {
        return new ApiResponse<>(true, data, message, LocalDateTime.now());
    }
}
