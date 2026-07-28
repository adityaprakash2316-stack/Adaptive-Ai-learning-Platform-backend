package com.smart.tutor.integration.event.subscriber;

import com.smart.tutor.integration.event.EventRegistry;
import com.smart.tutor.integration.event.ServiceCallCompletedEvent;
import com.smart.tutor.integration.logging.StructuredLogger;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class IntegrationEventListener implements IntegrationEventSubscriber<ServiceCallCompletedEvent> {

    private final StructuredLogger structuredLogger;
    private final EventRegistry eventRegistry;

    public IntegrationEventListener(StructuredLogger structuredLogger, EventRegistry eventRegistry) {
        this.structuredLogger = structuredLogger;
        this.eventRegistry = eventRegistry;
    }

    @PostConstruct
    public void register() {
        eventRegistry.register(ServiceCallCompletedEvent.class, this);
    }

    @Override
    public void onEvent(ServiceCallCompletedEvent event) {
        structuredLogger.info("integration.event.service_call_completed", Map.of(
                "serviceId", event.getServiceId(),
                "success", event.isSuccess(),
                "durationMs", event.getDurationMs()));
    }
}
