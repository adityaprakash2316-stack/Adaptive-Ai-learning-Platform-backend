package com.smart.tutor.pipeline.exception;

public class PipelineConfigurationException extends AiPipelineException {

    public PipelineConfigurationException(String message) {
        super(message);
    }

    public PipelineConfigurationException(String message, Throwable cause) {
        super(message, cause);
    }
}
