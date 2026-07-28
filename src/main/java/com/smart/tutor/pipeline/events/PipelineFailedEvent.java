package com.smart.tutor.pipeline.events;

public class PipelineFailedEvent extends PipelineDomainEvent {

    private final String errorMessage;

    public PipelineFailedEvent(Object source, String pipelineId, String errorMessage) {
        super(source, pipelineId);
        this.errorMessage = errorMessage;
    }

    public String getErrorMessage() {
        return errorMessage;
    }
}
