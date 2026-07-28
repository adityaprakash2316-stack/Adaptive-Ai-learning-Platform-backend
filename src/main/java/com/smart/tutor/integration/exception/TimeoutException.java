package com.smart.tutor.integration.exception;

public class TimeoutException extends IntegrationException {

    public TimeoutException(String message) {
        super(message);
    }

    public TimeoutException(String message, Throwable cause) {
        super(message, cause);
    }
}
