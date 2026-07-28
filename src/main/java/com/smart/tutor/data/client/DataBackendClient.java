package com.smart.tutor.data.client;

import com.smart.tutor.data.configuration.DataClientProperties;
import com.smart.tutor.data.exception.DataGovernanceException;
import com.smart.tutor.integration.communication.ClientDispatchService;
import com.smart.tutor.integration.dto.HttpMethodType;
import com.smart.tutor.integration.dto.IntegrationRequest;
import com.smart.tutor.integration.dto.IntegrationResponse;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class DataBackendClient {

    private final ClientDispatchService clientDispatchService;
    private final DataClientProperties dataClientProperties;

    public DataBackendClient(ClientDispatchService clientDispatchService, DataClientProperties dataClientProperties) {
        this.clientDispatchService = clientDispatchService;
        this.dataClientProperties = dataClientProperties;
    }

    public IntegrationResponse<String> get(String relativePath) {
        return send(relativePath, HttpMethodType.GET, null);
    }

    public IntegrationResponse<String> post(String relativePath, Object body) {
        return send(relativePath, HttpMethodType.POST, body);
    }

    private IntegrationResponse<String> send(String relativePath, HttpMethodType method, Object body) {
        String path = dataClientProperties.getBasePath() + relativePath;
        IntegrationRequest request = new IntegrationRequest(
                dataClientProperties.getMlBackendServiceId(),
                path,
                method,
                Map.of("Content-Type", "application/json"),
                Map.of(),
                body,
                null);
        try {
            return clientDispatchService.dispatch(request);
        } catch (Exception exception) {
            throw new DataGovernanceException("ML data backend call failed for " + path, exception);
        }
    }
}
