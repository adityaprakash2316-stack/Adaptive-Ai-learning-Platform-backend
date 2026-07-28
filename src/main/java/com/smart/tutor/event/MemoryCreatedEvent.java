package com.smart.tutor.event;

import com.smart.tutor.memory.model.MemoryEventType;

import java.time.LocalDateTime;

public record MemoryCreatedEvent(
        Long entryId,
        Long studentId,
        Long sessionId,
        Long conceptId,
        MemoryEventType eventType,
        double importance,
        LocalDateTime occurredAt
) {
    public MemoryCreatedEvent {
        if (occurredAt == null) {
            occurredAt = LocalDateTime.now();
        }
    }
}

