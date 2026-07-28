package com.smart.tutor.integration.event;

public class ServiceCallCompletedEvent extends ApplicationIntegrationEvent {

    private final String serviceId;
    private final boolean success;
    private final long durationMs;

    public ServiceCallCompletedEvent(EventMetadata eventMetadata, String serviceId, boolean success, long durationMs) {
        super(eventMetadata);
        this.serviceId = serviceId;
        this.success = success;
        this.durationMs = durationMs;
    }

    public String getServiceId() {
        return serviceId;
    }

    public boolean isSuccess() {
        return success;
    }

    public long getDurationMs() {
        return durationMs;
    }
}
