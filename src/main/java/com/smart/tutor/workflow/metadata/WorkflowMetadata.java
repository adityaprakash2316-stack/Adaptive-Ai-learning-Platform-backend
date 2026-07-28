package com.smart.tutor.workflow.metadata;

import java.time.Instant;

public record WorkflowMetadata(
        String workflowId,
        String workflowName,
        String version,
        Instant registeredAt) {

    public static WorkflowMetadata of(String workflowName) {
        return new WorkflowMetadata(java.util.UUID.randomUUID().toString(), workflowName, "1.0", Instant.now());
    }
}
