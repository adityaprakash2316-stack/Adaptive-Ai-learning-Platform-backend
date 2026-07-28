package com.smart.tutor.pipeline.coordination;

import com.smart.tutor.pipeline.exception.PipelineExecutionException;
import org.springframework.stereotype.Component;

import java.util.function.Supplier;

@Component
public class ExecutionCoordinator {

    private final PipelineSynchronizationService pipelineSynchronizationService;
    private final PipelineDependencyManager pipelineDependencyManager;

    public ExecutionCoordinator(PipelineSynchronizationService pipelineSynchronizationService,
                                 PipelineDependencyManager pipelineDependencyManager) {
        this.pipelineSynchronizationService = pipelineSynchronizationService;
        this.pipelineDependencyManager = pipelineDependencyManager;
    }

    public <T> T coordinateExecution(String pipelineId, Supplier<T> executionAction) {
        if (!pipelineDependencyManager.dependenciesSatisfied(pipelineId)) {
            throw new PipelineExecutionException("Unsatisfied dependencies for pipeline: " + pipelineId);
        }
        if (!pipelineSynchronizationService.tryLock(pipelineId)) {
            throw new PipelineExecutionException("Pipeline is already executing: " + pipelineId);
        }
        try {
            return executionAction.get();
        } finally {
            pipelineSynchronizationService.unlock(pipelineId);
        }
    }
}
