package com.smart.tutor.pipeline.events;

public class PipelineCreatedEvent extends PipelineDomainEvent {

    public PipelineCreatedEvent(Object source, String pipelineId) {
        super(source, pipelineId);
    }
}
