package com.smart.tutor.pipeline.mapper;

import com.smart.tutor.integration.dto.HttpMethodType;
import com.smart.tutor.integration.dto.IntegrationRequest;
import com.smart.tutor.pipeline.configuration.PipelineClientProperties;
import com.smart.tutor.pipeline.dto.PipelineExecutionDTO;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class PipelineRequestMapper {

    private final PipelineClientProperties pipelineClientProperties;

    public PipelineRequestMapper(PipelineClientProperties pipelineClientProperties) {
        this.pipelineClientProperties = pipelineClientProperties;
    }

    public IntegrationRequest toExecutionRequest(PipelineExecutionDTO pipelineExecutionDTO) {
        String path = pipelineClientProperties.getBasePath() + "/" + pipelineExecutionDTO.pipelineId() + "/execute";
        return new IntegrationRequest(
                pipelineClientProperties.getMlBackendServiceId(),
                path,
                HttpMethodType.POST,
                Map.of("Content-Type", "application/json"),
                Map.of(),
                pipelineExecutionDTO.parameters(),
                null);
    }

    public IntegrationRequest toStatusRequest(String pipelineId, String executionId) {
        String path = pipelineClientProperties.getBasePath() + "/" + pipelineId + "/executions/" + executionId + "/status";
        return IntegrationRequest.of(pipelineClientProperties.getMlBackendServiceId(), path, HttpMethodType.GET);
    }

    public IntegrationRequest toCancelRequest(String pipelineId, String executionId) {
        String path = pipelineClientProperties.getBasePath() + "/" + pipelineId + "/executions/" + executionId + "/cancel";
        return IntegrationRequest.of(pipelineClientProperties.getMlBackendServiceId(), path, HttpMethodType.POST);
    }

    public IntegrationRequest toHealthRequest() {
        return IntegrationRequest.of(pipelineClientProperties.getMlBackendServiceId(), "/actuator/health", HttpMethodType.GET);
    }
}
