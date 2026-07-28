package com.smart.tutor.integration.exception;

public class CommunicationException extends IntegrationException {

    public CommunicationException(String message) {
        super(message);
    }

    public CommunicationException(String message, Throwable cause) {
        super(message, cause);
    }
}
