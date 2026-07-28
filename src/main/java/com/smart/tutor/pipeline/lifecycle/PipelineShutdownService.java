package com.smart.tutor.pipeline.lifecycle;

import com.smart.tutor.pipeline.events.PipelineEventPublisher;
import org.springframework.stereotype.Component;

@Component
public class PipelineShutdownService {

    private final PipelineStateService pipelineStateService;
    private final PipelineEventPublisher pipelineEventPublisher;

    public PipelineShutdownService(PipelineStateService pipelineStateService, PipelineEventPublisher pipelineEventPublisher) {
        this.pipelineStateService = pipelineStateService;
        this.pipelineEventPublisher = pipelineEventPublisher;
    }

    public void stop(String pipelineId) {
        pipelineStateService.setState(pipelineId, PipelineLifecycleState.STOPPED);
        pipelineEventPublisher.cancelled(this, pipelineId);
    }
}
