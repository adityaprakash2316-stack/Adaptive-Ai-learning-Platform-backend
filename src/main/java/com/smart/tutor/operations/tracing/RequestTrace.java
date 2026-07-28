package com.smart.tutor.operations.tracing;

import java.time.Instant;

public record RequestTrace(
        String traceId,
        String correlationId,
        String requestUri,
        Instant startedAt) {

    public static RequestTrace start(String traceId, String correlationId, String requestUri) {
        return new RequestTrace(traceId, correlationId, requestUri, Instant.now());
    }
}
