package com.smart.tutor.pipeline.exception;

public class PipelineLifecycleException extends AiPipelineException {

    public PipelineLifecycleException(String message) {
        super(message);
    }

    public PipelineLifecycleException(String message, Throwable cause) {
        super(message, cause);
    }
}
