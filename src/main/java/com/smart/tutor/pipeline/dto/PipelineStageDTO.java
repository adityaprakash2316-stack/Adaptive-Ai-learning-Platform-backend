package com.smart.tutor.pipeline.dto;

public record PipelineStageDTO(
        String stageName,
        int order,
        String description) {
}
