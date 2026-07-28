package com.smart.tutor.pipeline.exception;

public class PipelineValidationException extends AiPipelineException {

    public PipelineValidationException(String message) {
        super(message);
    }

    public PipelineValidationException(String message, Throwable cause) {
        super(message, cause);
    }
}
