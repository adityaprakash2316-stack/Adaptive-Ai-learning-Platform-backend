package com.smart.tutor.pipeline.events;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;

@Component
public class PipelineEventPublisher {

    private final ApplicationEventPublisher applicationEventPublisher;

    public PipelineEventPublisher(ApplicationEventPublisher applicationEventPublisher) {
        this.applicationEventPublisher = applicationEventPublisher;
    }

    public void created(Object source, String pipelineId) {
        applicationEventPublisher.publishEvent(new PipelineCreatedEvent(source, pipelineId));
    }

    public void started(Object source, String pipelineId) {
        applicationEventPublisher.publishEvent(new PipelineStartedEvent(source, pipelineId));
    }

    public void completed(Object source, String pipelineId) {
        applicationEventPublisher.publishEvent(new PipelineCompletedEvent(source, pipelineId));
    }

    public void failed(Object source, String pipelineId, String errorMessage) {
        applicationEventPublisher.publishEvent(new PipelineFailedEvent(source, pipelineId, errorMessage));
    }

    public void cancelled(Object source, String pipelineId) {
        applicationEventPublisher.publishEvent(new PipelineCancelledEvent(source, pipelineId));
    }

    public void reloaded(Object source, String pipelineId) {
        applicationEventPublisher.publishEvent(new PipelineReloadedEvent(source, pipelineId));
    }

    public void paused(Object source, String pipelineId) {
        applicationEventPublisher.publishEvent(new PipelinePausedEvent(source, pipelineId));
    }

    public void resumed(Object source, String pipelineId) {
        applicationEventPublisher.publishEvent(new PipelineResumedEvent(source, pipelineId));
    }
}
