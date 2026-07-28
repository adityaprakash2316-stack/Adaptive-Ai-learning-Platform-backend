package com.smart.tutor.pipeline.events;

public class PipelineResumedEvent extends PipelineDomainEvent {

    public PipelineResumedEvent(Object source, String pipelineId) {
        super(source, pipelineId);
    }
}
