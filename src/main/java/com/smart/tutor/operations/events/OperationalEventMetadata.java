package com.smart.tutor.operations.events;

import java.time.Instant;
import java.util.UUID;

public record OperationalEventMetadata(
        String eventId,
        String eventType,
        Instant occurredAt) {

    public static OperationalEventMetadata of(String eventType) {
        return new OperationalEventMetadata(UUID.randomUUID().toString(), eventType, Instant.now());
    }
}
