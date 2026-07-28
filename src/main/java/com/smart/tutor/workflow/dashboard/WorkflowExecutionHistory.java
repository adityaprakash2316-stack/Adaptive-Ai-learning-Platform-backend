package com.smart.tutor.workflow.dashboard;

import com.smart.tutor.workflow.WorkflowState;

import java.time.Instant;

public record WorkflowExecutionHistory(
        String workflowId,
        WorkflowState state,
        Instant recordedAt) {
}
