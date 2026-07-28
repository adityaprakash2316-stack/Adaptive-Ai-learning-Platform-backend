package com.smart.tutor.integration.exception;

public class GatewayException extends IntegrationException {

    public GatewayException(String message) {
        super(message);
    }

    public GatewayException(String message, Throwable cause) {
        super(message, cause);
    }
}
