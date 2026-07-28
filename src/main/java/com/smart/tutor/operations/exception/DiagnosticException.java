package com.smart.tutor.operations.exception;

public class DiagnosticException extends OperationsException {

    public DiagnosticException(String message) {
        super(message);
    }

    public DiagnosticException(String message, Throwable cause) {
        super(message, cause);
    }
}
