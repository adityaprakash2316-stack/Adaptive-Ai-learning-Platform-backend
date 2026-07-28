package com.smart.tutor.pipeline.execution;

import java.time.Instant;
import java.util.Map;

public record PipelineExecutionContext(
        String executionId,
        String pipelineId,
        String correlationId,
        Map<String, Object> parameters,
        Instant startedAt) {

    public PipelineExecutionContext {
        parameters = parameters == null ? Map.of() : Map.copyOf(parameters);
    }

    public static PipelineExecutionContext start(String pipelineId, String correlationId, Map<String, Object> parameters) {
        return new PipelineExecutionContext(java.util.UUID.randomUUID().toString(), pipelineId, correlationId, parameters, Instant.now());
    }
}
