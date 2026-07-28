package com.smart.tutor.workflow.exception;

public class WorkflowBaseException extends RuntimeException {

    public WorkflowBaseException(String message) {
        super(message);
    }

    public WorkflowBaseException(String message, Throwable cause) {
        super(message, cause);
    }
}
