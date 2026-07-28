package com.smart.tutor.workflow.dispatcher;

import com.smart.tutor.workflow.Workflow;
import com.smart.tutor.workflow.WorkflowContext;
import com.smart.tutor.workflow.WorkflowResult;
import com.smart.tutor.workflow.executor.WorkflowExecutor;
import com.smart.tutor.workflow.routing.WorkflowRouter;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
public class WorkflowDispatcher {

    private final WorkflowExecutor workflowExecutor;
    private final WorkflowRouter workflowRouter;

    public WorkflowDispatcher(WorkflowExecutor workflowExecutor, WorkflowRouter workflowRouter) {
        this.workflowExecutor = workflowExecutor;
        this.workflowRouter = workflowRouter;
    }

    public <INPUT, OUTPUT> WorkflowResult dispatch(Workflow<INPUT, OUTPUT> workflow, INPUT input, WorkflowContext workflowContext) {
        return workflowExecutor.executeSync(workflow, input, workflowContext);
    }

    public Optional<String> resolveRoute(WorkflowContext workflowContext) {
        return workflowRouter.route(workflowContext);
    }
}
