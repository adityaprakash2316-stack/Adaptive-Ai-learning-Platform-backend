package com.smart.tutor.workflow.exception;

public class BatchException extends WorkflowBaseException {

    public BatchException(String message) {
        super(message);
    }

    public BatchException(String message, Throwable cause) {
        super(message, cause);
    }
}
