package com.smart.tutor.pipeline.client;

import com.smart.tutor.pipeline.dto.PipelineExecutionDTO;
import com.smart.tutor.pipeline.dto.PipelineResultDTO;
import org.springframework.stereotype.Component;

@Component
public class PipelineExecutionClient {

    private final PipelineGateway pipelineGateway;

    public PipelineExecutionClient(PipelineGateway pipelineGateway) {
        this.pipelineGateway = pipelineGateway;
    }

    public PipelineResultDTO execute(PipelineExecutionDTO pipelineExecutionDTO) {
        return pipelineGateway.triggerExecution(pipelineExecutionDTO);
    }

    public boolean cancel(String pipelineId, String executionId) {
        return pipelineGateway.cancelExecution(pipelineId, executionId);
    }
}
