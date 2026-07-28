package com.smart.tutor.operations.events;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;

@Component
public class OperationalEventPublisher {

    private final ApplicationEventPublisher applicationEventPublisher;

    public OperationalEventPublisher(ApplicationEventPublisher applicationEventPublisher) {
        this.applicationEventPublisher = applicationEventPublisher;
    }

    public void publishHealthDegraded(Object source, String componentName, String reason) {
        applicationEventPublisher.publishEvent(new HealthDegradedEvent(source, componentName, reason));
    }

    public void publishSlowExecution(Object source, String operation, long durationMs) {
        applicationEventPublisher.publishEvent(new SlowExecutionDetectedEvent(source, operation, durationMs));
    }
}
