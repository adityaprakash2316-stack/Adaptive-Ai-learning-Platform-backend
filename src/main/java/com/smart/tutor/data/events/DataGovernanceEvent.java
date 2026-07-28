package com.smart.tutor.data.events;

import org.springframework.context.ApplicationEvent;

import java.time.Instant;
import java.util.UUID;

public abstract class DataGovernanceEvent extends ApplicationEvent {

    private final String eventId;
    private final Instant occurredAt;

    protected DataGovernanceEvent(Object source) {
        super(source);
        this.eventId = UUID.randomUUID().toString();
        this.occurredAt = Instant.now();
    }

    public String getEventId() {
        return eventId;
    }

    public Instant getOccurredAt() {
        return occurredAt;
    }
}
