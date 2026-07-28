package com.smart.tutor.workflow.exception;

public class WorkflowException extends WorkflowBaseException {

    public WorkflowException(String message) {
        super(message);
    }

    public WorkflowException(String message, Throwable cause) {
        super(message, cause);
    }
}
