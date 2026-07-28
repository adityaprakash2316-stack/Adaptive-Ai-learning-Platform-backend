package com.smart.tutor.data.approval;

import java.time.Instant;

public record ApprovalRequest(
        String requestId,
        String datasetId,
        String requestedBy,
        ApprovalStatus status,
        Instant requestedAt) {

    public static ApprovalRequest open(String datasetId, String requestedBy) {
        return new ApprovalRequest(java.util.UUID.randomUUID().toString(), datasetId, requestedBy, ApprovalStatus.PENDING, Instant.now());
    }

    public ApprovalRequest withStatus(ApprovalStatus newStatus) {
        return new ApprovalRequest(requestId, datasetId, requestedBy, newStatus, requestedAt);
    }
}
