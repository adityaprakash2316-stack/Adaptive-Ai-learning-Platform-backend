package com.smart.tutor.workflow.coordination;

import com.smart.tutor.workflow.Workflow;
import com.smart.tutor.workflow.WorkflowContext;
import com.smart.tutor.workflow.WorkflowResult;
import com.smart.tutor.workflow.dispatcher.WorkflowDispatcher;
import com.smart.tutor.workflow.exception.WorkflowExecutionException;
import com.smart.tutor.workflow.lifecycle.JobLifecycleState;
import com.smart.tutor.workflow.lifecycle.LifecycleTracker;
import org.springframework.stereotype.Component;

@Component
public class WorkflowCoordinator {

    private final WorkflowDispatcher workflowDispatcher;
    private final LifecycleTracker lifecycleTracker;

    public WorkflowCoordinator(WorkflowDispatcher workflowDispatcher, LifecycleTracker lifecycleTracker) {
        this.workflowDispatcher = workflowDispatcher;
        this.lifecycleTracker = lifecycleTracker;
    }

    public <INPUT, OUTPUT> WorkflowResult coordinate(Workflow<INPUT, OUTPUT> workflow, INPUT input, WorkflowContext workflowContext) {
        lifecycleTracker.transition(workflowContext.workflowId(), JobLifecycleState.RUNNING);
        try {
            WorkflowResult result = workflowDispatcher.dispatch(workflow, input, workflowContext);
            lifecycleTracker.transition(workflowContext.workflowId(), JobLifecycleState.COMPLETED);
            return result;
        } catch (WorkflowExecutionException exception) {
            lifecycleTracker.transition(workflowContext.workflowId(), JobLifecycleState.FAILED);
            return WorkflowResult.failed(workflowContext.workflowId(), exception.getMessage());
        }
    }
}
