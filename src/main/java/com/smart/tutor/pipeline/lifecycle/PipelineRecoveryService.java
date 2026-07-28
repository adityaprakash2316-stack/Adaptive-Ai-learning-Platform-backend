package com.smart.tutor.pipeline.lifecycle;

import com.smart.tutor.pipeline.configuration.LifecycleProperties;
import com.smart.tutor.pipeline.exception.PipelineLifecycleException;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

@Component
public class PipelineRecoveryService {

    private final PipelineStateService pipelineStateService;
    private final LifecycleProperties lifecycleProperties;
    private final Map<String, AtomicInteger> recoveryAttempts = new ConcurrentHashMap<>();

    public PipelineRecoveryService(PipelineStateService pipelineStateService, LifecycleProperties lifecycleProperties) {
        this.pipelineStateService = pipelineStateService;
        this.lifecycleProperties = lifecycleProperties;
    }

    public void recover(String pipelineId) {
        if (!lifecycleProperties.isAutoRecoveryEnabled()) {
            throw new PipelineLifecycleException("Auto recovery disabled for pipeline: " + pipelineId);
        }
        AtomicInteger attempts = recoveryAttempts.computeIfAbsent(pipelineId, key -> new AtomicInteger(0));
        if (attempts.incrementAndGet() > lifecycleProperties.getMaxRecoveryAttempts()) {
            pipelineStateService.setState(pipelineId, PipelineLifecycleState.STOPPED);
            throw new PipelineLifecycleException("Max recovery attempts exceeded for pipeline: " + pipelineId);
        }
        pipelineStateService.setState(pipelineId, PipelineLifecycleState.RECOVERING);
    }
}
