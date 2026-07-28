package com.smart.tutor.integration.event;

import com.smart.tutor.integration.event.subscriber.IntegrationEventSubscriber;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

@Component
public class EventRegistry {

    private final Map<Class<? extends IntegrationEvent>, List<IntegrationEventSubscriber<? extends IntegrationEvent>>> subscribers =
            new ConcurrentHashMap<>();

    public <E extends IntegrationEvent> void register(Class<E> eventType, IntegrationEventSubscriber<E> subscriber) {
        subscribers.computeIfAbsent(eventType, key -> new CopyOnWriteArrayList<>()).add(subscriber);
    }

    public List<IntegrationEventSubscriber<? extends IntegrationEvent>> subscribersFor(Class<? extends IntegrationEvent> eventType) {
        return subscribers.getOrDefault(eventType, List.of());
    }
}
