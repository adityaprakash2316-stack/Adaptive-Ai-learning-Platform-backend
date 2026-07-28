package com.smart.tutor.pipeline.dto;

import com.smart.tutor.pipeline.execution.PipelineExecutionSummary;

import java.time.Instant;
import java.util.List;

public record ExecutionDashboardDTO(
        List<PipelineExecutionSummary> summaries,
        Instant generatedAt) {
}
