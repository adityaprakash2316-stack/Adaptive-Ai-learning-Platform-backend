package com.smart.tutor.data.client;

import com.smart.tutor.integration.dto.IntegrationResponse;
import org.springframework.stereotype.Component;

@Component
public class RegistryClient {

    private final DataBackendClient dataBackendClient;

    public RegistryClient(DataBackendClient dataBackendClient) {
        this.dataBackendClient = dataBackendClient;
    }

    public IntegrationResponse<String> fetchRegistrySnapshot() {
        return dataBackendClient.get("/registry/snapshot");
    }
}
