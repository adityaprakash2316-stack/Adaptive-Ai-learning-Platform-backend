package com.smart.tutor.pipeline.events;

public class PipelineCancelledEvent extends PipelineDomainEvent {

    public PipelineCancelledEvent(Object source, String pipelineId) {
        super(source, pipelineId);
    }
}
