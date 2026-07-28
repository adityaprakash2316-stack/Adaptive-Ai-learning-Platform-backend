package com.smart.tutor.integration.event.publisher;

import com.smart.tutor.integration.event.EventRegistry;
import com.smart.tutor.integration.event.IntegrationEvent;
import com.smart.tutor.integration.event.subscriber.IntegrationEventSubscriber;
import org.springframework.stereotype.Component;

@Component
@SuppressWarnings("unchecked")
public class IntegrationEventPublisher {

    private final EventRegistry eventRegistry;

    public IntegrationEventPublisher(EventRegistry eventRegistry) {
        this.eventRegistry = eventRegistry;
    }

    public void publish(IntegrationEvent event) {
        for (IntegrationEventSubscriber<? extends IntegrationEvent> subscriber : eventRegistry.subscribersFor(event.getClass())) {
            ((IntegrationEventSubscriber<IntegrationEvent>) subscriber).onEvent(event);
        }
    }
}
