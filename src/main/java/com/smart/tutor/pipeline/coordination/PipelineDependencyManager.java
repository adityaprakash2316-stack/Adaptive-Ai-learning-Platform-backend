package com.smart.tutor.pipeline.coordination;

import com.smart.tutor.pipeline.lifecycle.PipelineLifecycleState;
import com.smart.tutor.pipeline.lifecycle.PipelineStateService;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class PipelineDependencyManager {

    private final Map<String, Set<String>> dependencies = new ConcurrentHashMap<>();
    private final PipelineStateService pipelineStateService;

    public PipelineDependencyManager(PipelineStateService pipelineStateService) {
        this.pipelineStateService = pipelineStateService;
    }

    public void declareDependencies(String pipelineId, Set<String> dependsOnPipelineIds) {
        dependencies.put(pipelineId, Set.copyOf(dependsOnPipelineIds));
    }

    public boolean dependenciesSatisfied(String pipelineId) {
        Set<String> requiredPipelines = dependencies.getOrDefault(pipelineId, Set.of());
        return requiredPipelines.stream()
                .allMatch(dependency -> pipelineStateService.getState(dependency) == PipelineLifecycleState.ACTIVE);
    }
}
