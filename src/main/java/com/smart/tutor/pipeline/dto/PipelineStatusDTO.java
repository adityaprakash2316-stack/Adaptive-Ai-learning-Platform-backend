package com.smart.tutor.pipeline.dto;

import java.time.Instant;

public record PipelineStatusDTO(
        String pipelineId,
        String executionId,
        String status,
        double progressPercent,
        Instant updatedAt) {
}
