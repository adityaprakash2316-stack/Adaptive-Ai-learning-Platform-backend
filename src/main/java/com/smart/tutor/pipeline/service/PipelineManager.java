package com.smart.tutor.pipeline.service;

import com.smart.tutor.pipeline.dto.PipelineDefinitionDTO;
import com.smart.tutor.pipeline.dto.PipelineExecutionDTO;
import com.smart.tutor.pipeline.dto.PipelineResultDTO;
import com.smart.tutor.pipeline.dto.PipelineSummaryDTO;
import com.smart.tutor.pipeline.lifecycle.PipelineLifecycleManager;
import com.smart.tutor.pipeline.lifecycle.PipelineLifecycleState;
import com.smart.tutor.pipeline.metadata.AiPipelineMetadata;
import com.smart.tutor.pipeline.metadata.PipelineDescriptor;
import com.smart.tutor.pipeline.orchestration.PipelineOrchestrator;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class PipelineManager {

    private final PipelineMetadataService pipelineMetadataService;
    private final PipelineCatalog pipelineCatalog;
    private final PipelineOrchestrator pipelineOrchestrator;
    private final PipelineLifecycleManager pipelineLifecycleManager;

    public PipelineManager(PipelineMetadataService pipelineMetadataService,
                            PipelineCatalog pipelineCatalog,
                            PipelineOrchestrator pipelineOrchestrator,
                            PipelineLifecycleManager pipelineLifecycleManager) {
        this.pipelineMetadataService = pipelineMetadataService;
        this.pipelineCatalog = pipelineCatalog;
        this.pipelineOrchestrator = pipelineOrchestrator;
        this.pipelineLifecycleManager = pipelineLifecycleManager;
    }

    public AiPipelineMetadata registerPipeline(AiPipelineMetadata metadata, PipelineDescriptor descriptor) {
        return pipelineMetadataService.registerPipeline(metadata, descriptor);
    }

    public List<PipelineSummaryDTO> catalog() {
        return pipelineCatalog.listCatalog();
    }

    public PipelineDefinitionDTO definition(String pipelineId) {
        return pipelineCatalog.getDefinition(pipelineId);
    }

    public PipelineResultDTO execute(PipelineExecutionDTO pipelineExecutionDTO) {
        return pipelineOrchestrator.orchestrateExecution(pipelineExecutionDTO);
    }

    public PipelineLifecycleState state(String pipelineId) {
        return pipelineLifecycleManager.currentState(pipelineId);
    }
}
