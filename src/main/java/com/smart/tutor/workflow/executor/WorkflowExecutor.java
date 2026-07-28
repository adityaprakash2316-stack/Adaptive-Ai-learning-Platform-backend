package com.smart.tutor.workflow.executor;

import com.smart.tutor.workflow.Workflow;
import com.smart.tutor.workflow.WorkflowContext;
import com.smart.tutor.workflow.WorkflowEngine;
import com.smart.tutor.workflow.WorkflowResult;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

import java.util.concurrent.CompletableFuture;

@Component
public class WorkflowExecutor {

    private final WorkflowEngine workflowEngine;

    public WorkflowExecutor(WorkflowEngine workflowEngine) {
        this.workflowEngine = workflowEngine;
    }

    public <INPUT, OUTPUT> WorkflowResult executeSync(Workflow<INPUT, OUTPUT> workflow, INPUT input, WorkflowContext workflowContext) {
        return workflowEngine.run(workflow, input, workflowContext);
    }

    @Async("workflowTaskExecutor")
    public <INPUT, OUTPUT> CompletableFuture<WorkflowResult> executeAsync(Workflow<INPUT, OUTPUT> workflow, INPUT input, WorkflowContext workflowContext) {
        return CompletableFuture.completedFuture(workflowEngine.run(workflow, input, workflowContext));
    }
}
