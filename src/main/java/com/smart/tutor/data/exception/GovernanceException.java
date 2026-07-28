package com.smart.tutor.data.exception;

public class GovernanceException extends DataGovernanceException {

    public GovernanceException(String message) {
        super(message);
    }

    public GovernanceException(String message, Throwable cause) {
        super(message, cause);
    }
}
