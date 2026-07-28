package com.smart.tutor.pipeline.dto;

public record PipelineStatisticsDTO(
        long totalPipelines,
        long activePipelines,
        long totalExecutions,
        long failedExecutions) {
}
