package com.smart.tutor.data.exception;

public class DataValidationException extends DataGovernanceException {

    public DataValidationException(String message) {
        super(message);
    }

    public DataValidationException(String message, Throwable cause) {
        super(message, cause);
    }
}
