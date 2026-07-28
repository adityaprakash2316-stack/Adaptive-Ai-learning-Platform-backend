package com.smart.tutor.operations.events;

import org.springframework.context.ApplicationEvent;

public class HealthDegradedEvent extends ApplicationEvent {

    private final OperationalEventMetadata metadata;
    private final String componentName;
    private final String reason;

    public HealthDegradedEvent(Object source, String componentName, String reason) {
        super(source);
        this.metadata = OperationalEventMetadata.of("HealthDegraded");
        this.componentName = componentName;
        this.reason = reason;
    }

    public OperationalEventMetadata getMetadata() {
        return metadata;
    }

    public String getComponentName() {
        return componentName;
    }

    public String getReason() {
        return reason;
    }
}
