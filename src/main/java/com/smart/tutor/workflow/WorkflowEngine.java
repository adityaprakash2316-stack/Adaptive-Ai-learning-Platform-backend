package com.smart.tutor.workflow;

import com.smart.tutor.workflow.events.WorkflowEventPublisher;
import com.smart.tutor.workflow.exception.WorkflowExecutionException;
import com.smart.tutor.workflow.registry.WorkflowRegistry;
import org.springframework.stereotype.Component;

@Component
public class WorkflowEngine {

    private final WorkflowRegistry workflowRegistry;
    private final WorkflowEventPublisher workflowEventPublisher;

    public WorkflowEngine(WorkflowRegistry workflowRegistry, WorkflowEventPublisher workflowEventPublisher) {
        this.workflowRegistry = workflowRegistry;
        this.workflowEventPublisher = workflowEventPublisher;
    }

    public <INPUT, OUTPUT> WorkflowResult run(Workflow<INPUT, OUTPUT> workflow, INPUT input, WorkflowContext workflowContext) {
        long startedAt = System.nanoTime();
        try {
            OUTPUT output = workflow.execute(input, workflowContext);
            long durationMs = (System.nanoTime() - startedAt) / 1_000_000;
            workflowEventPublisher.publishExecutionEvent(this, workflowContext.workflowId(), true, durationMs);
            return WorkflowResult.completed(workflowContext.workflowId(), output);
        } catch (Exception exception) {
            long durationMs = (System.nanoTime() - startedAt) / 1_000_000;
            workflowEventPublisher.publishExecutionEvent(this, workflowContext.workflowId(), false, durationMs);
            throw new WorkflowExecutionException("Workflow execution failed: " + workflow.name(), exception);
        }
    }

    public void registerWorkflowMetadata(com.smart.tutor.workflow.metadata.WorkflowMetadata workflowMetadata) {
        workflowRegistry.register(workflowMetadata);
    }
}
