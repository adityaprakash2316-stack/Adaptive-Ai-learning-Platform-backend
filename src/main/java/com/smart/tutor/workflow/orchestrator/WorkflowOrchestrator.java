package com.smart.tutor.workflow.orchestrator;

import com.smart.tutor.workflow.Workflow;
import com.smart.tutor.workflow.WorkflowContext;
import com.smart.tutor.workflow.WorkflowResult;
import com.smart.tutor.workflow.coordination.WorkflowCoordinator;
import com.smart.tutor.workflow.metadata.WorkflowMetadata;
import com.smart.tutor.workflow.registry.WorkflowRegistry;
import org.springframework.stereotype.Component;

@Component
public class WorkflowOrchestrator {

    private final WorkflowCoordinator workflowCoordinator;
    private final WorkflowRegistry workflowRegistry;

    public WorkflowOrchestrator(WorkflowCoordinator workflowCoordinator, WorkflowRegistry workflowRegistry) {
        this.workflowCoordinator = workflowCoordinator;
        this.workflowRegistry = workflowRegistry;
    }

    public <INPUT, OUTPUT> WorkflowResult orchestrate(Workflow<INPUT, OUTPUT> workflow, INPUT input, String correlationId) {
        WorkflowMetadata workflowMetadata = WorkflowMetadata.of(workflow.name());
        workflowRegistry.register(workflowMetadata);
        WorkflowContext workflowContext = new WorkflowContext(workflowMetadata.workflowId(), correlationId, java.util.Map.of());
        return workflowCoordinator.coordinate(workflow, input, workflowContext);
    }
}
