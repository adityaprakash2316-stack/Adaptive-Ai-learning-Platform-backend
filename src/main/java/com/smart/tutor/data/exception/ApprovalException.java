package com.smart.tutor.data.exception;

public class ApprovalException extends DataGovernanceException {

    public ApprovalException(String message) {
        super(message);
    }

    public ApprovalException(String message, Throwable cause) {
        super(message, cause);
    }
}
