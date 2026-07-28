package com.smart.tutor.pipeline.execution;

public record PipelineExecutionSummary(
        String pipelineId,
        long totalExecutions,
        long successfulExecutions,
        long failedExecutions,
        double averageDurationMs) {
}
