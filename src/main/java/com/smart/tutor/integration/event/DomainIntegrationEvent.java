package com.smart.tutor.integration.event;

public abstract class DomainIntegrationEvent implements IntegrationEvent {

    private final EventMetadata eventMetadata;

    protected DomainIntegrationEvent(EventMetadata eventMetadata) {
        this.eventMetadata = eventMetadata;
    }

    @Override
    public EventMetadata metadata() {
        return eventMetadata;
    }
}
