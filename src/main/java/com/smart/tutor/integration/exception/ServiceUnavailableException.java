package com.smart.tutor.integration.exception;

public class ServiceUnavailableException extends IntegrationException {

    private final String serviceId;

    public ServiceUnavailableException(String serviceId, String message) {
        super(message);
        this.serviceId = serviceId;
    }

    public ServiceUnavailableException(String serviceId, String message, Throwable cause) {
        super(message, cause);
        this.serviceId = serviceId;
    }

    public String getServiceId() {
        return serviceId;
    }
}
