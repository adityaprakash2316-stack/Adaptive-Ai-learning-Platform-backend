package com.smart.tutor.pipeline.client;

import com.smart.tutor.pipeline.dto.PipelineStatusDTO;
import org.springframework.stereotype.Component;

@Component
public class PipelineStatusClient {

    private final PipelineGateway pipelineGateway;

    public PipelineStatusClient(PipelineGateway pipelineGateway) {
        this.pipelineGateway = pipelineGateway;
    }

    public PipelineStatusDTO getStatus(String pipelineId, String executionId) {
        return pipelineGateway.fetchStatus(pipelineId, executionId);
    }
}
