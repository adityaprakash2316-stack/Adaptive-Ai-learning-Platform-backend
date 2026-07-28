package com.smart.tutor.pipeline.metadata;

import java.time.Instant;
import java.util.Set;

public record AiPipelineMetadata(
        String pipelineId,
        String pipelineName,
        String description,
        PipelineVersion version,
        Set<PipelineCapability> capabilities,
        Instant registeredAt) {

    public AiPipelineMetadata {
        capabilities = capabilities == null ? Set.of() : Set.copyOf(capabilities);
    }

    public static AiPipelineMetadata create(String pipelineName, String description, Set<PipelineCapability> capabilities) {
        return new AiPipelineMetadata(
                java.util.UUID.randomUUID().toString(),
                pipelineName,
                description,
                PipelineVersion.initial(),
                capabilities,
                Instant.now());
    }
}
