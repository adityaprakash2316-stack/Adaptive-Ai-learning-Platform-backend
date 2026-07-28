package com.smart.tutor.pipeline.lifecycle;

import com.smart.tutor.pipeline.events.PipelineEventPublisher;
import org.springframework.stereotype.Component;

@Component
public class PipelineReloadService {

    private final PipelineStateService pipelineStateService;
    private final PipelineEventPublisher pipelineEventPublisher;

    public PipelineReloadService(PipelineStateService pipelineStateService, PipelineEventPublisher pipelineEventPublisher) {
        this.pipelineStateService = pipelineStateService;
        this.pipelineEventPublisher = pipelineEventPublisher;
    }

    public void reload(String pipelineId) {
        pipelineStateService.setState(pipelineId, PipelineLifecycleState.ACTIVE);
        pipelineEventPublisher.reloaded(this, pipelineId);
    }
}
