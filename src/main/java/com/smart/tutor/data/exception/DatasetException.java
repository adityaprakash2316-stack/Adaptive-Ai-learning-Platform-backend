package com.smart.tutor.data.exception;

public class DatasetException extends DataGovernanceException {

    public DatasetException(String message) {
        super(message);
    }

    public DatasetException(String message, Throwable cause) {
        super(message, cause);
    }
}
