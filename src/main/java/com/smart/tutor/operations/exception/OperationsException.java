package com.smart.tutor.operations.exception;

public class OperationsException extends RuntimeException {

    public OperationsException(String message) {
        super(message);
    }

    public OperationsException(String message, Throwable cause) {
        super(message, cause);
    }
}
