package com.smart.tutor.workflow.approval;

import com.smart.tutor.data.approval.ApprovalStatus;
import com.smart.tutor.workflow.exception.WorkflowException;
import org.springframework.stereotype.Component;

@Component
public class WorkflowApprovalGate {

    private final WorkflowApprovalRegistry approvalRegistry;

    public WorkflowApprovalGate(WorkflowApprovalRegistry approvalRegistry) {
        this.approvalRegistry = approvalRegistry;
    }

    public WorkflowApprovalRequest requestApproval(String workflowId, String requestedBy) {
        return approvalRegistry.save(WorkflowApprovalRequest.open(workflowId, requestedBy));
    }

    public WorkflowApprovalRequest decide(String requestId, ApprovalStatus decision, String decisionNote) {
        WorkflowApprovalRequest current = approvalRegistry.find(requestId)
                .orElseThrow(() -> new WorkflowException("No approval request found: " + requestId));
        if (current.status() != ApprovalStatus.PENDING) {
            throw new WorkflowException("Approval request already finalized: " + requestId);
        }
        if (decision == ApprovalStatus.PENDING) {
            throw new WorkflowException("Cannot decide an approval request back to PENDING");
        }
        return approvalRegistry.save(current.decide(decision, decisionNote));
    }

    public boolean isApproved(String requestId) {
        return approvalRegistry.find(requestId)
                .map(request -> request.status() == ApprovalStatus.APPROVED)
                .orElse(false);
    }

    public boolean isPending(String requestId) {
        return approvalRegistry.find(requestId)
                .map(request -> request.status() == ApprovalStatus.PENDING)
                .orElse(false);
    }
}
