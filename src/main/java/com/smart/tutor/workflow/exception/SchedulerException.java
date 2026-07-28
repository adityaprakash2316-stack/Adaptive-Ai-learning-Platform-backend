package com.smart.tutor.workflow.exception;

public class SchedulerException extends WorkflowBaseException {

    public SchedulerException(String message) {
        super(message);
    }

    public SchedulerException(String message, Throwable cause) {
        super(message, cause);
    }
}
