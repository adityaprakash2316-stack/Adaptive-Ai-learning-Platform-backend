package com.smart.tutor.data.exception;

public class LineageException extends DataGovernanceException {

    public LineageException(String message) {
        super(message);
    }

    public LineageException(String message, Throwable cause) {
        super(message, cause);
    }
}
