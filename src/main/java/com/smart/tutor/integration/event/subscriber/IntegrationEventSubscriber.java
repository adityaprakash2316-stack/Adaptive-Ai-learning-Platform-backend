package com.smart.tutor.integration.event.subscriber;

import com.smart.tutor.integration.event.IntegrationEvent;

public interface IntegrationEventSubscriber<E extends IntegrationEvent> {

    void onEvent(E event);
}
