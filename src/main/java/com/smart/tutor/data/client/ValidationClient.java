package com.smart.tutor.data.client;

import com.smart.tutor.integration.dto.IntegrationResponse;
import org.springframework.stereotype.Component;

@Component
public class ValidationClient {

    private final DataBackendClient dataBackendClient;

    public ValidationClient(DataBackendClient dataBackendClient) {
        this.dataBackendClient = dataBackendClient;
    }

    public IntegrationResponse<String> requestValidation(String subjectId, Object payload) {
        return dataBackendClient.post("/validation/" + subjectId, payload);
    }
}
