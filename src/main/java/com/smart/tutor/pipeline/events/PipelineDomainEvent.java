package com.smart.tutor.pipeline.events;

import org.springframework.context.ApplicationEvent;

import java.time.Instant;
import java.util.UUID;

public abstract class PipelineDomainEvent extends ApplicationEvent {

    private final String eventId;
    private final String pipelineId;
    private final Instant occurredAt;

    protected PipelineDomainEvent(Object source, String pipelineId) {
        super(source);
        this.eventId = UUID.randomUUID().toString();
        this.pipelineId = pipelineId;
        this.occurredAt = Instant.now();
    }

    public String getEventId() {
        return eventId;
    }

    public String getPipelineId() {
        return pipelineId;
    }

    public Instant getOccurredAt() {
        return occurredAt;
    }
}
