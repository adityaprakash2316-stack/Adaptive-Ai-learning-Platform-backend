package com.smart.tutor.pipeline.registry;

import com.smart.tutor.pipeline.exception.PipelineRegistryException;
import com.smart.tutor.pipeline.metadata.AiPipelineMetadata;
import com.smart.tutor.pipeline.metadata.PipelineDescriptor;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class PipelineRegistryService {

    private final AiPipelineRegistry aiPipelineRegistry;

    public PipelineRegistryService(AiPipelineRegistry aiPipelineRegistry) {
        this.aiPipelineRegistry = aiPipelineRegistry;
    }

    public AiPipelineMetadata registerPipeline(AiPipelineMetadata metadata, PipelineDescriptor descriptor) {
        aiPipelineRegistry.register(metadata, descriptor);
        return metadata;
    }

    public AiPipelineMetadata requirePipeline(String pipelineId) {
        return aiPipelineRegistry.find(pipelineId)
                .orElseThrow(() -> new PipelineRegistryException("Pipeline not registered: " + pipelineId));
    }

    public List<AiPipelineMetadata> listPipelines() {
        return aiPipelineRegistry.findAll();
    }

    public void unregisterPipeline(String pipelineId) {
        aiPipelineRegistry.deregister(pipelineId);
    }
}
