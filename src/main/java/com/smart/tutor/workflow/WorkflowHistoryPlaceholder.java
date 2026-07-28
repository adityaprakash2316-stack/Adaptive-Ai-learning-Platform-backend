package com.smart.tutor.workflow;

import java.time.Instant;

public record WorkflowHistoryPlaceholder(
        String workflowId,
        WorkflowState finalState,
        Instant recordedAt) {
}
