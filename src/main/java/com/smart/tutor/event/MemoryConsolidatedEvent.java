package com.smart.tutor.event;

import java.time.LocalDateTime;

public record MemoryConsolidatedEvent(
        Long studentId,
        int groupsConsolidated,
        int entriesSuperseded,
        LocalDateTime occurredAt
) {
    public MemoryConsolidatedEvent {
        if (occurredAt == null) {
            occurredAt = LocalDateTime.now();
        }
    }
}

