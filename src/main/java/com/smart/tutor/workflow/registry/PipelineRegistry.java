package com.smart.tutor.workflow.registry;

import com.smart.tutor.workflow.metadata.PipelineMetadata;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class PipelineRegistry {

    private final Map<String, PipelineMetadata> pipelines = new ConcurrentHashMap<>();

    public void register(PipelineMetadata pipelineMetadata) {
        pipelines.put(pipelineMetadata.pipelineId(), pipelineMetadata);
    }

    public Optional<PipelineMetadata> find(String pipelineId) {
        return Optional.ofNullable(pipelines.get(pipelineId));
    }

    public List<PipelineMetadata> findAll() {
        return List.copyOf(pipelines.values());
    }
}
