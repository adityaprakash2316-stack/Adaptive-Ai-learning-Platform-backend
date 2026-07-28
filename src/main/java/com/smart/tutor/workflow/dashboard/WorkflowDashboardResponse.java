package com.smart.tutor.workflow.dashboard;

import com.smart.tutor.workflow.metadata.WorkflowMetadata;

import java.time.Instant;
import java.util.List;

public record WorkflowDashboardResponse(
        List<WorkflowMetadata> registeredWorkflows,
        WorkflowExecutionSummary executionSummary,
        Instant generatedAt) {
}
