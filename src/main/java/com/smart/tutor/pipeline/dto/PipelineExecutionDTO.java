package com.smart.tutor.pipeline.dto;

import java.util.Map;

public record PipelineExecutionDTO(
        String pipelineId,
        Map<String, Object> parameters,
        boolean async) {

    public PipelineExecutionDTO {
        parameters = parameters == null ? Map.of() : Map.copyOf(parameters);
    }
}
