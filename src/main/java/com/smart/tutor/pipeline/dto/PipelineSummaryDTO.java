package com.smart.tutor.pipeline.dto;

public record PipelineSummaryDTO(
        String pipelineId,
        String pipelineName,
        String status,
        String latestVersion) {
}
