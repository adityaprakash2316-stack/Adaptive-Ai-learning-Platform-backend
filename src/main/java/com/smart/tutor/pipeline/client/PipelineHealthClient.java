package com.smart.tutor.pipeline.client;

import org.springframework.stereotype.Component;

@Component
public class PipelineHealthClient {

    private final PipelineGateway pipelineGateway;

    public PipelineHealthClient(PipelineGateway pipelineGateway) {
        this.pipelineGateway = pipelineGateway;
    }

    public boolean isMlBackendHealthy() {
        try {
            return pipelineGateway.fetchHealth();
        } catch (Exception exception) {
            return false;
        }
    }
}
