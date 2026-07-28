package com.smart.tutor.event;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;

@Component
public class MemoryEventPublisher {

    private final ApplicationEventPublisher delegate;

    public MemoryEventPublisher(ApplicationEventPublisher delegate) {
        this.delegate = delegate;
    }

    public void publishMemoryCreated(MemoryCreatedEvent event) {
        delegate.publishEvent(event);
    }

    public void publishMemoryConsolidated(MemoryConsolidatedEvent event) {
        delegate.publishEvent(event);
    }

    public void publishMemoryArchived(MemoryArchivedEvent event) {
        delegate.publishEvent(event);
    }
}

