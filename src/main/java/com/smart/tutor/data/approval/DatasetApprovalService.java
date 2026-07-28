package com.smart.tutor.data.approval;

import com.smart.tutor.data.events.DataGovernanceEventPublisher;
import com.smart.tutor.data.exception.ApprovalException;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class DatasetApprovalService {

    private final Map<String, ApprovalRequest> requestsById = new ConcurrentHashMap<>();
    private final ApprovalWorkflow approvalWorkflow;
    private final ApprovalHistory approvalHistory;
    private final DataGovernanceEventPublisher dataGovernanceEventPublisher;

    public DatasetApprovalService(ApprovalWorkflow approvalWorkflow,
                                   ApprovalHistory approvalHistory,
                                   DataGovernanceEventPublisher dataGovernanceEventPublisher) {
        this.approvalWorkflow = approvalWorkflow;
        this.approvalHistory = approvalHistory;
        this.dataGovernanceEventPublisher = dataGovernanceEventPublisher;
    }

    public ApprovalRequest submit(String datasetId, String requestedBy) {
        ApprovalRequest approvalRequest = ApprovalRequest.open(datasetId, requestedBy);
        requestsById.put(approvalRequest.requestId(), approvalRequest);
        approvalHistory.record(approvalRequest);
        return approvalRequest;
    }

    public ApprovalRequest approve(String requestId, String approvedBy) {
        ApprovalRequest updated = transition(requestId, ApprovalStatus.APPROVED);
        dataGovernanceEventPublisher.datasetApproved(this, updated.datasetId(), approvedBy);
        return updated;
    }

    public ApprovalRequest reject(String requestId) {
        return transition(requestId, ApprovalStatus.REJECTED);
    }

    private ApprovalRequest transition(String requestId, ApprovalStatus targetStatus) {
        ApprovalRequest current = requestsById.get(requestId);
        if (current == null) {
            throw new ApprovalException("Approval request not found: " + requestId);
        }
        ApprovalRequest updated = approvalWorkflow.transition(current, targetStatus);
        requestsById.put(requestId, updated);
        approvalHistory.record(updated);
        return updated;
    }

    public java.util.List<ApprovalRequest> historyFor(String datasetId) {
        return approvalHistory.historyFor(datasetId);
    }
}
