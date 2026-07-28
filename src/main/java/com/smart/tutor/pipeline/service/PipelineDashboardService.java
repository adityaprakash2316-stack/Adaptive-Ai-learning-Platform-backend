package com.smart.tutor.pipeline.service;

import com.smart.tutor.pipeline.dto.ExecutionDashboardDTO;
import com.smart.tutor.pipeline.dto.HealthDashboardDTO;
import com.smart.tutor.pipeline.dto.PipelineDashboardDTO;
import com.smart.tutor.pipeline.dto.PipelineStatisticsDTO;
import com.smart.tutor.pipeline.dto.PipelineSummaryDTO;
import com.smart.tutor.pipeline.dto.VersionDashboardDTO;
import com.smart.tutor.pipeline.execution.PipelineExecutionSummary;
import com.smart.tutor.pipeline.lifecycle.PipelineLifecycleState;
import com.smart.tutor.pipeline.lifecycle.PipelineStateService;
import com.smart.tutor.pipeline.metadata.AiPipelineMetadata;
import com.smart.tutor.pipeline.orchestration.PipelineExecutionManager;
import com.smart.tutor.pipeline.registry.PipelineRegistryService;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Component
public class PipelineDashboardService {

    private final PipelineCatalog pipelineCatalog;
    private final PipelineRegistryService pipelineRegistryService;
    private final PipelineStateService pipelineStateService;
    private final PipelineExecutionManager pipelineExecutionManager;
    private final PipelineDiscoveryService pipelineDiscoveryService;

    public PipelineDashboardService(PipelineCatalog pipelineCatalog,
                                     PipelineRegistryService pipelineRegistryService,
                                     PipelineStateService pipelineStateService,
                                     PipelineExecutionManager pipelineExecutionManager,
                                     PipelineDiscoveryService pipelineDiscoveryService) {
        this.pipelineCatalog = pipelineCatalog;
        this.pipelineRegistryService = pipelineRegistryService;
        this.pipelineStateService = pipelineStateService;
        this.pipelineExecutionManager = pipelineExecutionManager;
        this.pipelineDiscoveryService = pipelineDiscoveryService;
    }

    public PipelineDashboardDTO buildPipelineDashboard() {
        List<PipelineSummaryDTO> pipelines = pipelineCatalog.listCatalog();
        List<PipelineExecutionSummary> summaries = pipelines.stream()
                .map(pipeline -> pipelineExecutionManager.summarize(pipeline.pipelineId()))
                .toList();
        long activeCount = pipelines.stream()
                .filter(pipeline -> PipelineLifecycleState.ACTIVE.name().equals(pipeline.status()))
                .count();
        long totalExecutions = summaries.stream().mapToLong(PipelineExecutionSummary::totalExecutions).sum();
        long failedExecutions = summaries.stream().mapToLong(PipelineExecutionSummary::failedExecutions).sum();
        PipelineStatisticsDTO statistics = new PipelineStatisticsDTO(pipelines.size(), activeCount, totalExecutions, failedExecutions);
        return new PipelineDashboardDTO(pipelines, statistics, Instant.now());
    }

    public ExecutionDashboardDTO buildExecutionDashboard() {
        List<PipelineExecutionSummary> summaries = pipelineRegistryService.listPipelines().stream()
                .map(metadata -> pipelineExecutionManager.summarize(metadata.pipelineId()))
                .toList();
        return new ExecutionDashboardDTO(summaries, Instant.now());
    }

    public VersionDashboardDTO buildVersionDashboard() {
        Map<String, com.smart.tutor.pipeline.metadata.PipelineVersion> versions = pipelineRegistryService.listPipelines().stream()
                .collect(Collectors.toMap(AiPipelineMetadata::pipelineId, AiPipelineMetadata::version));
        return new VersionDashboardDTO(versions);
    }

    public HealthDashboardDTO buildHealthDashboard() {
        return new HealthDashboardDTO(pipelineDiscoveryService.isMlBackendAvailable(), Instant.now());
    }
}
