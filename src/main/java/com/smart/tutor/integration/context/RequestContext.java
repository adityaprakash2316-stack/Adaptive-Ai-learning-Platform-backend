package com.smart.tutor.integration.context;

import java.time.Instant;

public record RequestContext(
        String correlationId,
        String traceId,
        String sourceService,
        Instant startedAt) {

    public static RequestContext start(String correlationId, String traceId, String sourceService) {
        return new RequestContext(correlationId, traceId, sourceService, Instant.now());
    }
}
