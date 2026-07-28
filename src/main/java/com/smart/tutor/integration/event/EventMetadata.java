package com.smart.tutor.integration.event;

import java.time.Instant;

public record EventMetadata(
        String eventId,
        String eventType,
        Instant occurredAt,
        String correlationId) {

    public static EventMetadata of(String eventType, String correlationId) {
        return new EventMetadata(java.util.UUID.randomUUID().toString(), eventType, Instant.now(), correlationId);
    }
}
