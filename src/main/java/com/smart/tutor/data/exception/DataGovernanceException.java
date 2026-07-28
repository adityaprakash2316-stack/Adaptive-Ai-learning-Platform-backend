package com.smart.tutor.data.exception;

public class DataGovernanceException extends RuntimeException {

    public DataGovernanceException(String message) {
        super(message);
    }

    public DataGovernanceException(String message, Throwable cause) {
        super(message, cause);
    }
}
