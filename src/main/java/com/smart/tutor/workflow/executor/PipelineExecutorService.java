package com.smart.tutor.workflow.executor;

import com.smart.tutor.workflow.pipeline.PipelineCoordinator;
import com.smart.tutor.workflow.pipeline.PipelineStage;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.concurrent.CompletableFuture;

@Component
public class PipelineExecutorService {

    private final PipelineCoordinator pipelineCoordinator;

    public PipelineExecutorService(PipelineCoordinator pipelineCoordinator) {
        this.pipelineCoordinator = pipelineCoordinator;
    }

    public <T> T executeSync(String pipelineId, List<PipelineStage<T>> stages, T input) {
        return pipelineCoordinator.coordinate(pipelineId, stages, input);
    }

    @Async("workflowTaskExecutor")
    public <T> CompletableFuture<T> executeAsync(String pipelineId, List<PipelineStage<T>> stages, T input) {
        return CompletableFuture.completedFuture(pipelineCoordinator.coordinate(pipelineId, stages, input));
    }
}
