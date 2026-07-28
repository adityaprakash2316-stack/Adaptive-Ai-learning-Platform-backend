package com.smart.tutor.pipeline.exception;

public class PipelineIntegrationException extends AiPipelineException {

    public PipelineIntegrationException(String message) {
        super(message);
    }

    public PipelineIntegrationException(String message, Throwable cause) {
        super(message, cause);
    }
}
