package com.smart.tutor.data.approval;

import com.smart.tutor.data.exception.ApprovalException;
import org.springframework.stereotype.Component;

@Component
public class ApprovalWorkflow {

    public ApprovalRequest transition(ApprovalRequest current, ApprovalStatus targetStatus) {
        if (current.status() != ApprovalStatus.PENDING) {
            throw new ApprovalException("Approval request already finalized: " + current.requestId());
        }
        if (targetStatus == ApprovalStatus.PENDING) {
            throw new ApprovalException("Cannot transition an approval request back to PENDING");
        }
        return current.withStatus(targetStatus);
    }
}
