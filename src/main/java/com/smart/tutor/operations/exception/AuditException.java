package com.smart.tutor.operations.exception;

public class AuditException extends OperationsException {

    public AuditException(String message) {
        super(message);
    }

    public AuditException(String message, Throwable cause) {
        super(message, cause);
    }
}
