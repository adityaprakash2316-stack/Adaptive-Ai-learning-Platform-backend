package com.smart.tutor.pipeline.controller;

import com.smart.tutor.pipeline.dto.ExecutionDashboardDTO;
import com.smart.tutor.pipeline.dto.HealthDashboardDTO;
import com.smart.tutor.pipeline.dto.PipelineConfigurationDTO;
import com.smart.tutor.pipeline.dto.PipelineDashboardDTO;
import com.smart.tutor.pipeline.dto.PipelineDefinitionDTO;
import com.smart.tutor.pipeline.dto.PipelineExecutionDTO;
import com.smart.tutor.pipeline.dto.PipelineResultDTO;
import com.smart.tutor.pipeline.dto.PipelineStatusDTO;
import com.smart.tutor.pipeline.dto.PipelineSummaryDTO;
import com.smart.tutor.pipeline.dto.VersionDashboardDTO;
import com.smart.tutor.pipeline.execution.PipelineExecutionHistory;
import com.smart.tutor.pipeline.lifecycle.PipelineLifecycleManager;
import com.smart.tutor.pipeline.lifecycle.PipelineLifecycleState;
import com.smart.tutor.pipeline.orchestration.PipelineExecutionManager;
import com.smart.tutor.pipeline.service.PipelineConfigurationService;
import com.smart.tutor.pipeline.service.PipelineDashboardService;
import com.smart.tutor.pipeline.service.PipelineHistoryService;
import com.smart.tutor.pipeline.service.PipelineManager;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/pipeline")
public class PipelineController {

    private final PipelineManager pipelineManager;
    private final PipelineLifecycleManager pipelineLifecycleManager;
    private final PipelineHistoryService pipelineHistoryService;
    private final PipelineExecutionManager pipelineExecutionManager;
    private final PipelineConfigurationService pipelineConfigurationService;
    private final PipelineDashboardService pipelineDashboardService;

    public PipelineController(PipelineManager pipelineManager,
                               PipelineLifecycleManager pipelineLifecycleManager,
                               PipelineHistoryService pipelineHistoryService,
                               PipelineExecutionManager pipelineExecutionManager,
                               PipelineConfigurationService pipelineConfigurationService,
                               PipelineDashboardService pipelineDashboardService) {
        this.pipelineManager = pipelineManager;
        this.pipelineLifecycleManager = pipelineLifecycleManager;
        this.pipelineHistoryService = pipelineHistoryService;
        this.pipelineExecutionManager = pipelineExecutionManager;
        this.pipelineConfigurationService = pipelineConfigurationService;
        this.pipelineDashboardService = pipelineDashboardService;
    }

    @GetMapping("/catalog")
    public ResponseEntity<List<PipelineSummaryDTO>> catalog() {
        return ResponseEntity.ok(pipelineManager.catalog());
    }

    @GetMapping("/{pipelineId}")
    public ResponseEntity<PipelineDefinitionDTO> details(@PathVariable String pipelineId) {
        return ResponseEntity.ok(pipelineManager.definition(pipelineId));
    }

    @GetMapping("/{pipelineId}/status")
    public ResponseEntity<PipelineStatusDTO> status(@PathVariable String pipelineId, @RequestParam String executionId) {
        return ResponseEntity.ok(pipelineExecutionManager.checkStatus(pipelineId, executionId));
    }

    @PostMapping("/execute")
    public ResponseEntity<PipelineResultDTO> execute(@Valid @RequestBody PipelineExecutionDTO pipelineExecutionDTO) {
        return ResponseEntity.ok(pipelineManager.execute(pipelineExecutionDTO));
    }

    @GetMapping("/{pipelineId}/history")
    public ResponseEntity<PipelineExecutionHistory> history(@PathVariable String pipelineId) {
        return ResponseEntity.ok(pipelineHistoryService.getHistory(pipelineId));
    }

    @GetMapping("/{pipelineId}/lifecycle")
    public ResponseEntity<Map<String, PipelineLifecycleState>> lifecycle(@PathVariable String pipelineId) {
        return ResponseEntity.ok(Map.of("state", pipelineLifecycleManager.currentState(pipelineId)));
    }

    @PostMapping("/{pipelineId}/lifecycle/stop")
    public ResponseEntity<Void> stop(@PathVariable String pipelineId) {
        pipelineLifecycleManager.stop(pipelineId);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{pipelineId}/lifecycle/reload")
    public ResponseEntity<Void> reload(@PathVariable String pipelineId) {
        pipelineLifecycleManager.reload(pipelineId);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/{pipelineId}/configuration")
    public ResponseEntity<PipelineConfigurationDTO> saveConfiguration(@PathVariable String pipelineId,
                                                                       @RequestBody PipelineConfigurationDTO configurationDTO) {
        return ResponseEntity.ok(pipelineConfigurationService.saveConfiguration(configurationDTO));
    }

    @GetMapping("/dashboard")
    public ResponseEntity<PipelineDashboardDTO> dashboard() {
        return ResponseEntity.ok(pipelineDashboardService.buildPipelineDashboard());
    }

    @GetMapping("/dashboard/executions")
    public ResponseEntity<ExecutionDashboardDTO> executionDashboard() {
        return ResponseEntity.ok(pipelineDashboardService.buildExecutionDashboard());
    }

    @GetMapping("/dashboard/versions")
    public ResponseEntity<VersionDashboardDTO> versionDashboard() {
        return ResponseEntity.ok(pipelineDashboardService.buildVersionDashboard());
    }

    @GetMapping("/dashboard/health")
    public ResponseEntity<HealthDashboardDTO> healthDashboard() {
        return ResponseEntity.ok(pipelineDashboardService.buildHealthDashboard());
    }
}
