package com.smart.tutor.workflow.pipeline;

import com.smart.tutor.workflow.events.WorkflowEventPublisher;
import com.smart.tutor.workflow.exception.PipelineException;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class PipelineCoordinator {

    private final PipelineEngine pipelineEngine;
    private final WorkflowEventPublisher workflowEventPublisher;

    public PipelineCoordinator(PipelineEngine pipelineEngine, WorkflowEventPublisher workflowEventPublisher) {
        this.pipelineEngine = pipelineEngine;
        this.workflowEventPublisher = workflowEventPublisher;
    }

    public <T> T coordinate(String pipelineId, List<PipelineStage<T>> stages, T input) {
        PipelineContext pipelineContext = new PipelineContext(pipelineId, java.util.Map.of());
        try {
            return pipelineEngine.run(stages, input, pipelineContext);
        } catch (Exception exception) {
            throw new PipelineException("Pipeline execution failed: " + pipelineId, exception);
        }
    }
}
