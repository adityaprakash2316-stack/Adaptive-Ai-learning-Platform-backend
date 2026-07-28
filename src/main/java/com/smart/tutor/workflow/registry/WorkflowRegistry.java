package com.smart.tutor.workflow.registry;

import com.smart.tutor.workflow.metadata.WorkflowMetadata;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class WorkflowRegistry {

    private final Map<String, WorkflowMetadata> workflows = new ConcurrentHashMap<>();

    public void register(WorkflowMetadata workflowMetadata) {
        workflows.put(workflowMetadata.workflowId(), workflowMetadata);
    }

    public Optional<WorkflowMetadata> find(String workflowId) {
        return Optional.ofNullable(workflows.get(workflowId));
    }

    public List<WorkflowMetadata> findAll() {
        return List.copyOf(workflows.values());
    }
}
