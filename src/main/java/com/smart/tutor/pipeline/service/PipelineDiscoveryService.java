package com.smart.tutor.pipeline.service;

import com.smart.tutor.pipeline.client.PipelineHealthClient;
import com.smart.tutor.pipeline.metadata.AiPipelineMetadata;
import com.smart.tutor.pipeline.metadata.PipelineCapability;
import com.smart.tutor.pipeline.registry.PipelineRegistryService;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class PipelineDiscoveryService {

    private final PipelineRegistryService pipelineRegistryService;
    private final PipelineHealthClient pipelineHealthClient;

    public PipelineDiscoveryService(PipelineRegistryService pipelineRegistryService, PipelineHealthClient pipelineHealthClient) {
        this.pipelineRegistryService = pipelineRegistryService;
        this.pipelineHealthClient = pipelineHealthClient;
    }

    public List<AiPipelineMetadata> discoverByCapability(PipelineCapability capability) {
        return pipelineRegistryService.listPipelines().stream()
                .filter(metadata -> metadata.capabilities().contains(capability))
                .toList();
    }

    public boolean isMlBackendAvailable() {
        return pipelineHealthClient.isMlBackendHealthy();
    }
}
