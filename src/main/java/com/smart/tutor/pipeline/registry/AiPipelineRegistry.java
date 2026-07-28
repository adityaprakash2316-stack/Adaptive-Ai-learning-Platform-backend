package com.smart.tutor.pipeline.registry;

import com.smart.tutor.pipeline.exception.PipelineRegistryException;
import com.smart.tutor.pipeline.metadata.AiPipelineMetadata;
import com.smart.tutor.pipeline.metadata.PipelineDescriptor;
import com.smart.tutor.pipeline.configuration.PipelineRegistryProperties;
import com.smart.tutor.pipeline.repository.PipelineRegistryRepository;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
public class AiPipelineRegistry {

    private final PipelineRegistryRepository pipelineRegistryRepository;
    private final PipelineRegistryProperties pipelineRegistryProperties;

    public AiPipelineRegistry(PipelineRegistryRepository pipelineRegistryRepository, PipelineRegistryProperties pipelineRegistryProperties) {
        this.pipelineRegistryRepository = pipelineRegistryRepository;
        this.pipelineRegistryProperties = pipelineRegistryProperties;
    }

    public void register(AiPipelineMetadata metadata, PipelineDescriptor descriptor) {
        if (!pipelineRegistryRepository.exists(metadata.pipelineId())
                && pipelineRegistryRepository.findAll().size() >= pipelineRegistryProperties.getMaxRegisteredPipelines()) {
            throw new PipelineRegistryException("Pipeline registry capacity exceeded");
        }
        pipelineRegistryRepository.save(metadata, descriptor);
    }

    public void deregister(String pipelineId) {
        pipelineRegistryRepository.delete(pipelineId);
    }

    public Optional<AiPipelineMetadata> find(String pipelineId) {
        return pipelineRegistryRepository.findMetadata(pipelineId);
    }

    public List<AiPipelineMetadata> findAll() {
        return pipelineRegistryRepository.findAll();
    }
}
