package com.smart.tutor.integration.event;

public abstract class ApplicationIntegrationEvent implements IntegrationEvent {

    private final EventMetadata eventMetadata;

    protected ApplicationIntegrationEvent(EventMetadata eventMetadata) {
        this.eventMetadata = eventMetadata;
    }

    @Override
    public EventMetadata metadata() {
        return eventMetadata;
    }
}
