package com.smart.tutor.workflow.exception;

public class TaskException extends WorkflowBaseException {

    public TaskException(String message) {
        super(message);
    }

    public TaskException(String message, Throwable cause) {
        super(message, cause);
    }
}
