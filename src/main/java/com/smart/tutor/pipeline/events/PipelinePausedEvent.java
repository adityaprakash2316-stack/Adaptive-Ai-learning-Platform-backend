package com.smart.tutor.pipeline.events;

public class PipelinePausedEvent extends PipelineDomainEvent {

    public PipelinePausedEvent(Object source, String pipelineId) {
        super(source, pipelineId);
    }
}
