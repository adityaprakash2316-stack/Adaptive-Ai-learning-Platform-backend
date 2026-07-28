package com.smart.tutor.integration.exception;

public class RetryException extends IntegrationException {

    private final int attemptsMade;

    public RetryException(String message, int attemptsMade, Throwable cause) {
        super(message, cause);
        this.attemptsMade = attemptsMade;
    }

    public int getAttemptsMade() {
        return attemptsMade;
    }
}
