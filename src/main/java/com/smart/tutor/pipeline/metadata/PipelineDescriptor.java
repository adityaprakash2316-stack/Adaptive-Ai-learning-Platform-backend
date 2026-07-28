package com.smart.tutor.pipeline.metadata;

import java.util.List;

public record PipelineDescriptor(
        String pipelineId,
        List<String> stageNames,
        String entryPoint) {

    public PipelineDescriptor {
        stageNames = stageNames == null ? List.of() : List.copyOf(stageNames);
    }
}
