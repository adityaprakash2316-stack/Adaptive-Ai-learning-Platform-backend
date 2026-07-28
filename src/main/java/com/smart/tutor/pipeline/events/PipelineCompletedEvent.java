package com.smart.tutor.pipeline.events;

public class PipelineCompletedEvent extends PipelineDomainEvent {

    public PipelineCompletedEvent(Object source, String pipelineId) {
        super(source, pipelineId);
    }
}
