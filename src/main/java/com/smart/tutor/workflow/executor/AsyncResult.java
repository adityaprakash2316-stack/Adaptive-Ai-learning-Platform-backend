package com.smart.tutor.workflow.executor;

import java.time.Instant;

public record AsyncResult<T>(
        String operationId,
        boolean completed,
        boolean success,
        T value,
        String errorMessage,
        Instant completedAt) {

    public static <T> AsyncResult<T> pending(String operationId) {
        return new AsyncResult<>(operationId, false, false, null, null, null);
    }

    public static <T> AsyncResult<T> success(String operationId, T value) {
        return new AsyncResult<>(operationId, true, true, value, null, Instant.now());
    }

    public static <T> AsyncResult<T> failure(String operationId, String errorMessage) {
        return new AsyncResult<>(operationId, true, false, null, errorMessage, Instant.now());
    }
}
