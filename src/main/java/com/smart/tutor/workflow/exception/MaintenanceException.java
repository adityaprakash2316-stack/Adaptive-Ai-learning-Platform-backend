package com.smart.tutor.workflow.exception;

public class MaintenanceException extends WorkflowBaseException {

    public MaintenanceException(String message) {
        super(message);
    }

    public MaintenanceException(String message, Throwable cause) {
        super(message, cause);
    }
}
