package com.smart.tutor.pipeline.dto;

import com.smart.tutor.pipeline.metadata.PipelineVersion;

import java.util.Map;

public record VersionDashboardDTO(
        Map<String, PipelineVersion> versionsByPipeline) {
}
