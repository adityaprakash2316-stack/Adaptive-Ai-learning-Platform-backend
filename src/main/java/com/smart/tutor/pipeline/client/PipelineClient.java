package com.smart.tutor.pipeline.client;

import com.smart.tutor.integration.communication.ClientDispatchService;
import com.smart.tutor.integration.dto.IntegrationRequest;
import com.smart.tutor.integration.dto.IntegrationResponse;
import com.smart.tutor.pipeline.exception.PipelineIntegrationException;
import org.springframework.stereotype.Component;

@Component
public class PipelineClient {

    private final ClientDispatchService clientDispatchService;

    public PipelineClient(ClientDispatchService clientDispatchService) {
        this.clientDispatchService = clientDispatchService;
    }

    public IntegrationResponse<String> send(IntegrationRequest integrationRequest) {
        try {
            return clientDispatchService.dispatch(integrationRequest);
        } catch (Exception exception) {
            throw new PipelineIntegrationException("ML backend call failed for " + integrationRequest.path(), exception);
        }
    }
}
