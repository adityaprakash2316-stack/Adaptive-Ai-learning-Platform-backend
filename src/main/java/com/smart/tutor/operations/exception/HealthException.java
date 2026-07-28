package com.smart.tutor.operations.exception;

public class HealthException extends OperationsException {

    public HealthException(String message) {
        super(message);
    }

    public HealthException(String message, Throwable cause) {
        super(message, cause);
    }
}
