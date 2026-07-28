package com.smart.tutor.operations.exception;

public class TracingException extends OperationsException {

    public TracingException(String message) {
        super(message);
    }

    public TracingException(String message, Throwable cause) {
        super(message, cause);
    }
}
