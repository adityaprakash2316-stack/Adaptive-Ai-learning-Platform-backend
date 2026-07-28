package com.smart.tutor.data.exception;

public class RegistryException extends DataGovernanceException {

    public RegistryException(String message) {
        super(message);
    }

    public RegistryException(String message, Throwable cause) {
        super(message, cause);
    }
}
