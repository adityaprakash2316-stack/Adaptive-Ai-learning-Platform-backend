package com.smart.tutor.operations.exception;

public class AlertException extends OperationsException {

    public AlertException(String message) {
        super(message);
    }

    public AlertException(String message, Throwable cause) {
        super(message, cause);
    }
}
