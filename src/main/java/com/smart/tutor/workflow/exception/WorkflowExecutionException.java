package com.smart.tutor.workflow.exception;

public class WorkflowExecutionException extends WorkflowBaseException {

    public WorkflowExecutionException(String message) {
        super(message);
    }

    public WorkflowExecutionException(String message, Throwable cause) {
        super(message, cause);
    }
}
