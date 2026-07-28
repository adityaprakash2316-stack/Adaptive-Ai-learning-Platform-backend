package com.smart.tutor.pipeline.repository;

import com.smart.tutor.pipeline.metadata.AiPipelineMetadata;
import com.smart.tutor.pipeline.metadata.PipelineDescriptor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class PipelineRegistryRepository {

    private final Map<String, AiPipelineMetadata> metadataStore = new ConcurrentHashMap<>();
    private final Map<String, PipelineDescriptor> descriptorStore = new ConcurrentHashMap<>();

    public void save(AiPipelineMetadata metadata, PipelineDescriptor descriptor) {
        metadataStore.put(metadata.pipelineId(), metadata);
        descriptorStore.put(metadata.pipelineId(), descriptor);
    }

    public void delete(String pipelineId) {
        metadataStore.remove(pipelineId);
        descriptorStore.remove(pipelineId);
    }

    public Optional<AiPipelineMetadata> findMetadata(String pipelineId) {
        return Optional.ofNullable(metadataStore.get(pipelineId));
    }

    public Optional<PipelineDescriptor> findDescriptor(String pipelineId) {
        return Optional.ofNullable(descriptorStore.get(pipelineId));
    }

    public List<AiPipelineMetadata> findAll() {
        return List.copyOf(metadataStore.values());
    }

    public boolean exists(String pipelineId) {
        return metadataStore.containsKey(pipelineId);
    }
}
