package com.smart.tutor.pipeline.dto;

import java.util.List;
import java.util.Set;

public record PipelineDefinitionDTO(
        String pipelineId,
        String pipelineName,
        String description,
        List<PipelineStageDTO> stages,
        Set<String> capabilities) {

    public PipelineDefinitionDTO {
        stages = stages == null ? List.of() : List.copyOf(stages);
        capabilities = capabilities == null ? Set.of() : Set.copyOf(capabilities);
    }
}
