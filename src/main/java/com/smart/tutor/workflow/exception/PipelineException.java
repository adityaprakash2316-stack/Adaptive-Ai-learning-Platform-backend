package com.smart.tutor.workflow.exception;

public class PipelineException extends WorkflowBaseException {

    public PipelineException(String message) {
        super(message);
    }

    public PipelineException(String message, Throwable cause) {
        super(message, cause);
    }
}
