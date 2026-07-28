package com.smart.tutor.pipeline.events;

public class PipelineStartedEvent extends PipelineDomainEvent {

    public PipelineStartedEvent(Object source, String pipelineId) {
        super(source, pipelineId);
    }
}
