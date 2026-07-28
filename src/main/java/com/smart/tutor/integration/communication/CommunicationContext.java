package com.smart.tutor.integration.communication;

import java.time.Instant;

public record CommunicationContext(
        String correlationId,
        String sourceService,
        String targetService,
        Instant initiatedAt) {

    public static CommunicationContext start(String correlationId, String sourceService, String targetService) {
        return new CommunicationContext(correlationId, sourceService, targetService, Instant.now());
    }
}
