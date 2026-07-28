package com.smart.tutor.pipeline.dto;

import java.util.Map;

public record PipelineResultDTO(
        String pipelineId,
        String executionId,
        boolean success,
        Map<String, Object> output,
        String errorMessage) {

    public PipelineResultDTO {
        output = output == null ? Map.of() : Map.copyOf(output);
    }
}
