package com.smart.tutor.event;

import java.time.LocalDateTime;

public record MemoryArchivedEvent(
        Long studentId,
        int archivedCount,
        LocalDateTime occurredAt
) {
    public MemoryArchivedEvent {
        if (occurredAt == null) {
            occurredAt = LocalDateTime.now();
        }
    }
}

