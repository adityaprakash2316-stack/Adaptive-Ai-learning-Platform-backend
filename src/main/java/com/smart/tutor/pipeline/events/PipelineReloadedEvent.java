package com.smart.tutor.pipeline.events;

public class PipelineReloadedEvent extends PipelineDomainEvent {

    public PipelineReloadedEvent(Object source, String pipelineId) {
        super(source, pipelineId);
    }
}
