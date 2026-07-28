package com.smart.tutor.pipeline.exception;

public class PipelineExecutionException extends AiPipelineException {

    public PipelineExecutionException(String message) {
        super(message);
    }

    public PipelineExecutionException(String message, Throwable cause) {
        super(message, cause);
    }
}
