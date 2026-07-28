package com.smart.tutor.workflow.approval;

import com.smart.tutor.data.approval.ApprovalStatus;

import java.time.Instant;
import java.util.UUID;

public record WorkflowApprovalRequest(String requestId, String workflowId, String requestedBy,
                                       ApprovalStatus status, String decisionNote, Instant requestedAt, Instant decidedAt) {

    public static WorkflowApprovalRequest open(String workflowId, String requestedBy) {
        return new WorkflowApprovalRequest(UUID.randomUUID().toString(), workflowId, requestedBy,
                ApprovalStatus.PENDING, null, Instant.now(), null);
    }

    public WorkflowApprovalRequest decide(ApprovalStatus decision, String decisionNote) {
        return new WorkflowApprovalRequest(requestId, workflowId, requestedBy, decision, decisionNote, requestedAt, Instant.now());
    }
}
