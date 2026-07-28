package com.smart.tutor.workflow.executor;

import java.time.Instant;

public record AsyncContext(
        String operationId,
        String correlationId,
        Instant submittedAt) {

    public static AsyncContext submit(String correlationId) {
        return new AsyncContext(java.util.UUID.randomUUID().toString(), correlationId, Instant.now());
    }
}
