package com.smart.tutor.pipeline.dto;

import java.util.Map;

public record PipelineConfigurationDTO(
        String pipelineId,
        Map<String, Object> parameters) {

    public PipelineConfigurationDTO {
        parameters = parameters == null ? Map.of() : Map.copyOf(parameters);
    }
}
