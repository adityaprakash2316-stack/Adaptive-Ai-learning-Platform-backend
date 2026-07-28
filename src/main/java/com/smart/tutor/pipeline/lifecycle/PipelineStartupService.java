package com.smart.tutor.pipeline.lifecycle;

import com.smart.tutor.pipeline.events.PipelineEventPublisher;
import org.springframework.stereotype.Component;

@Component
public class PipelineStartupService {

    private final PipelineStateService pipelineStateService;
    private final PipelineEventPublisher pipelineEventPublisher;

    public PipelineStartupService(PipelineStateService pipelineStateService, PipelineEventPublisher pipelineEventPublisher) {
        this.pipelineStateService = pipelineStateService;
        this.pipelineEventPublisher = pipelineEventPublisher;
    }

    public void start(String pipelineId) {
        pipelineStateService.setState(pipelineId, PipelineLifecycleState.ACTIVE);
        pipelineEventPublisher.started(this, pipelineId);
    }
}
