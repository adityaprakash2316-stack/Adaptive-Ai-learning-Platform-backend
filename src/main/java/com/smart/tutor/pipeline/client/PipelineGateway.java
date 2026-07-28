package com.smart.tutor.pipeline.client;

import com.smart.tutor.integration.dto.IntegrationResponse;
import com.smart.tutor.pipeline.dto.PipelineExecutionDTO;
import com.smart.tutor.pipeline.dto.PipelineResultDTO;
import com.smart.tutor.pipeline.dto.PipelineStatusDTO;
import com.smart.tutor.pipeline.mapper.PipelineRequestMapper;
import com.smart.tutor.pipeline.mapper.PipelineResponseMapper;
import org.springframework.stereotype.Component;

@Component
public class PipelineGateway {

    private final PipelineClient pipelineClient;
    private final PipelineRequestMapper pipelineRequestMapper;
    private final PipelineResponseMapper pipelineResponseMapper;

    public PipelineGateway(PipelineClient pipelineClient,
                            PipelineRequestMapper pipelineRequestMapper,
                            PipelineResponseMapper pipelineResponseMapper) {
        this.pipelineClient = pipelineClient;
        this.pipelineRequestMapper = pipelineRequestMapper;
        this.pipelineResponseMapper = pipelineResponseMapper;
    }

    public PipelineResultDTO triggerExecution(PipelineExecutionDTO pipelineExecutionDTO) {
        IntegrationResponse<String> response = pipelineClient.send(pipelineRequestMapper.toExecutionRequest(pipelineExecutionDTO));
        return pipelineResponseMapper.toResultDTO(response);
    }

    public PipelineStatusDTO fetchStatus(String pipelineId, String executionId) {
        IntegrationResponse<String> response = pipelineClient.send(pipelineRequestMapper.toStatusRequest(pipelineId, executionId));
        return pipelineResponseMapper.toStatusDTO(response);
    }

    public boolean cancelExecution(String pipelineId, String executionId) {
        IntegrationResponse<String> response = pipelineClient.send(pipelineRequestMapper.toCancelRequest(pipelineId, executionId));
        return response.success();
    }

    public boolean fetchHealth() {
        IntegrationResponse<String> response = pipelineClient.send(pipelineRequestMapper.toHealthRequest());
        return response.success();
    }
}
