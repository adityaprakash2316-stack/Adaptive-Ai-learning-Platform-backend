package com.smart.tutor.pipeline.service;

import com.smart.tutor.pipeline.events.PipelineEventPublisher;
import com.smart.tutor.pipeline.metadata.AiPipelineMetadata;
import com.smart.tutor.pipeline.metadata.PipelineDescriptor;
import com.smart.tutor.pipeline.registry.PipelineRegistryService;
import com.smart.tutor.pipeline.validation.PipelineValidator;
import org.springframework.stereotype.Component;

@Component
public class PipelineMetadataService {

    private final PipelineRegistryService pipelineRegistryService;
    private final PipelineValidator pipelineValidator;
    private final PipelineEventPublisher pipelineEventPublisher;

    public PipelineMetadataService(PipelineRegistryService pipelineRegistryService,
                                    PipelineValidator pipelineValidator,
                                    PipelineEventPublisher pipelineEventPublisher) {
        this.pipelineRegistryService = pipelineRegistryService;
        this.pipelineValidator = pipelineValidator;
        this.pipelineEventPublisher = pipelineEventPublisher;
    }

    public AiPipelineMetadata registerPipeline(AiPipelineMetadata metadata, PipelineDescriptor descriptor) {
        pipelineValidator.validate(metadata);
        AiPipelineMetadata registered = pipelineRegistryService.registerPipeline(metadata, descriptor);
        pipelineEventPublisher.created(this, registered.pipelineId());
        return registered;
    }

    public AiPipelineMetadata getMetadata(String pipelineId) {
        return pipelineRegistryService.requirePipeline(pipelineId);
    }
}
