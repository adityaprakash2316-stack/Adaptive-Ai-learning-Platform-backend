package com.smart.tutor.pipeline.service;

import com.smart.tutor.pipeline.dto.PipelineDefinitionDTO;
import com.smart.tutor.pipeline.dto.PipelineStageDTO;
import com.smart.tutor.pipeline.dto.PipelineSummaryDTO;
import com.smart.tutor.pipeline.lifecycle.PipelineStateService;
import com.smart.tutor.pipeline.metadata.AiPipelineMetadata;
import com.smart.tutor.pipeline.metadata.PipelineDescriptor;
import com.smart.tutor.pipeline.registry.PipelineRegistryService;
import com.smart.tutor.pipeline.repository.PipelineRegistryRepository;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.IntStream;

@Component
public class PipelineCatalog {

    private final PipelineRegistryService pipelineRegistryService;
    private final PipelineRegistryRepository pipelineRegistryRepository;
    private final PipelineStateService pipelineStateService;

    public PipelineCatalog(PipelineRegistryService pipelineRegistryService,
                            PipelineRegistryRepository pipelineRegistryRepository,
                            PipelineStateService pipelineStateService) {
        this.pipelineRegistryService = pipelineRegistryService;
        this.pipelineRegistryRepository = pipelineRegistryRepository;
        this.pipelineStateService = pipelineStateService;
    }

    public List<PipelineSummaryDTO> listCatalog() {
        return pipelineRegistryService.listPipelines().stream()
                .map(metadata -> new PipelineSummaryDTO(
                        metadata.pipelineId(),
                        metadata.pipelineName(),
                        pipelineStateService.getState(metadata.pipelineId()).name(),
                        metadata.version().versionLabel()))
                .toList();
    }

    public PipelineDefinitionDTO getDefinition(String pipelineId) {
        AiPipelineMetadata metadata = pipelineRegistryService.requirePipeline(pipelineId);
        PipelineDescriptor descriptor = pipelineRegistryRepository.findDescriptor(pipelineId)
                .orElse(new PipelineDescriptor(pipelineId, List.of(), null));
        List<PipelineStageDTO> stages = IntStream.range(0, descriptor.stageNames().size())
                .mapToObj(index -> new PipelineStageDTO(descriptor.stageNames().get(index), index, null))
                .toList();
        return new PipelineDefinitionDTO(
                metadata.pipelineId(),
                metadata.pipelineName(),
                metadata.description(),
                stages,
                metadata.capabilities().stream().map(Enum::name).collect(java.util.stream.Collectors.toSet()));
    }
}
