package com.smart.tutor.pipeline.exception;

public class PipelineRegistryException extends AiPipelineException {

    public PipelineRegistryException(String message) {
        super(message);
    }

    public PipelineRegistryException(String message, Throwable cause) {
        super(message, cause);
    }
}
