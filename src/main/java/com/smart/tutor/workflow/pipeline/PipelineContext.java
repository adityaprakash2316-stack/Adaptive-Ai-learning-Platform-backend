package com.smart.tutor.workflow.pipeline;

import java.util.Map;

public record PipelineContext(
        String pipelineId,
        Map<String, Object> attributes) {

    public PipelineContext {
        attributes = attributes == null ? Map.of() : Map.copyOf(attributes);
    }
}
