package com.smart.tutor.workflow.dashboard;

public record WorkflowExecutionSummary(
        long totalExecutions,
        long successfulExecutions,
        long failedExecutions) {
}
