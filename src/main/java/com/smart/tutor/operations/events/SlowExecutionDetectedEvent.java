package com.smart.tutor.operations.events;

import org.springframework.context.ApplicationEvent;

public class SlowExecutionDetectedEvent extends ApplicationEvent {

    private final OperationalEventMetadata metadata;
    private final String operation;
    private final long durationMs;

    public SlowExecutionDetectedEvent(Object source, String operation, long durationMs) {
        super(source);
        this.metadata = OperationalEventMetadata.of("SlowExecutionDetected");
        this.operation = operation;
        this.durationMs = durationMs;
    }

    public OperationalEventMetadata getMetadata() {
        return metadata;
    }

    public String getOperation() {
        return operation;
    }

    public long getDurationMs() {
        return durationMs;
    }
}
