package com.smart.tutor.pipeline.lifecycle;

import org.springframework.stereotype.Component;

@Component
public class PipelineLifecycleManager {

    private final PipelineStartupService pipelineStartupService;
    private final PipelineShutdownService pipelineShutdownService;
    private final PipelineReloadService pipelineReloadService;
    private final PipelineRecoveryService pipelineRecoveryService;
    private final PipelineStateService pipelineStateService;

    public PipelineLifecycleManager(PipelineStartupService pipelineStartupService,
                                     PipelineShutdownService pipelineShutdownService,
                                     PipelineReloadService pipelineReloadService,
                                     PipelineRecoveryService pipelineRecoveryService,
                                     PipelineStateService pipelineStateService) {
        this.pipelineStartupService = pipelineStartupService;
        this.pipelineShutdownService = pipelineShutdownService;
        this.pipelineReloadService = pipelineReloadService;
        this.pipelineRecoveryService = pipelineRecoveryService;
        this.pipelineStateService = pipelineStateService;
    }

    public void start(String pipelineId) {
        pipelineStartupService.start(pipelineId);
    }

    public void stop(String pipelineId) {
        pipelineShutdownService.stop(pipelineId);
    }

    public void reload(String pipelineId) {
        pipelineReloadService.reload(pipelineId);
    }

    public void recover(String pipelineId) {
        pipelineRecoveryService.recover(pipelineId);
    }

    public PipelineLifecycleState currentState(String pipelineId) {
        return pipelineStateService.getState(pipelineId);
    }
}
