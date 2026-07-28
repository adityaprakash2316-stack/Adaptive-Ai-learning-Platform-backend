package com.smart.tutor.workflow;

import java.time.Instant;

public record WorkflowResult(
        String workflowId,
        WorkflowState state,
        Object output,
        String errorMessage,
        Instant completedAt) {

    public static WorkflowResult completed(String workflowId, Object output) {
        return new WorkflowResult(workflowId, WorkflowState.COMPLETED, output, null, Instant.now());
    }

    public static WorkflowResult failed(String workflowId, String errorMessage) {
        return new WorkflowResult(workflowId, WorkflowState.FAILED, null, errorMessage, Instant.now());
    }

    public static WorkflowResult awaitingApproval(String workflowId, String approvalRequestId) {
        return new WorkflowResult(workflowId, WorkflowState.WAITING_APPROVAL, approvalRequestId, null, Instant.now());
    }
}
