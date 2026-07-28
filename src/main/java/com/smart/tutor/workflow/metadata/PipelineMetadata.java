package com.smart.tutor.workflow.metadata;

import java.time.Instant;

public record PipelineMetadata(
        String pipelineId,
        String pipelineName,
        int stageCount,
        Instant registeredAt) {
}
