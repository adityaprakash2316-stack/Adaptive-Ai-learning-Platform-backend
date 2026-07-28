package com.smart.tutor.workflow.events;

import org.springframework.context.ApplicationEvent;

import java.time.Instant;
import java.util.UUID;

public abstract class WorkflowEvent extends ApplicationEvent {

    private final String eventId;
    private final Instant occurredAt;

    protected WorkflowEvent(Object source) {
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
