package com.smart.tutor.pipeline.dto;

import java.time.Instant;
import java.util.List;

public record PipelineDashboardDTO(
        List<PipelineSummaryDTO> pipelines,
        PipelineStatisticsDTO statistics,
        Instant generatedAt) {
}
