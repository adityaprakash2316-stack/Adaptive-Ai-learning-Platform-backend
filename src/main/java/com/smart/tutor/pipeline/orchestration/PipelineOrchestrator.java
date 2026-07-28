package com.smart.tutor.pipeline.orchestration;

import com.smart.tutor.pipeline.dto.PipelineExecutionDTO;
import com.smart.tutor.pipeline.dto.PipelineResultDTO;
import com.smart.tutor.pipeline.execution.PipelineExecutionSummary;
import com.smart.tutor.pipeline.lifecycle.PipelineLifecycleManager;
import org.springframework.stereotype.Component;

@Component
public class PipelineOrchestrator {

    private final PipelineDispatcher pipelineDispatcher;
    private final PipelineExecutionManager pipelineExecutionManager;
    private final PipelineLifecycleManager pipelineLifecycleManager;

    public PipelineOrchestrator(PipelineDispatcher pipelineDispatcher,
                                 PipelineExecutionManager pipelineExecutionManager,
                                 PipelineLifecycleManager pipelineLifecycleManager) {
        this.pipelineDispatcher = pipelineDispatcher;
        this.pipelineExecutionManager = pipelineExecutionManager;
        this.pipelineLifecycleManager = pipelineLifecycleManager;
    }

    public PipelineResultDTO orchestrateExecution(PipelineExecutionDTO pipelineExecutionDTO) {
        pipelineLifecycleManager.start(pipelineExecutionDTO.pipelineId());
        return pipelineDispatcher.dispatch(pipelineExecutionDTO);
    }

    public PipelineExecutionSummary executionSummary(String pipelineId) {
        return pipelineExecutionManager.summarize(pipelineId);
    }
}
