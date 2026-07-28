package com.smart.tutor.pipeline.execution;

import java.time.Instant;

public record PipelineExecutionRecord(
        String executionId,
        String pipelineId,
        PipelineExecutionStatus status,
        Instant startedAt,
        Instant completedAt,
        String errorMessage) {
}
