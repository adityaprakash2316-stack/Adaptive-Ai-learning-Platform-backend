package com.smart.tutor.data.client;

import com.smart.tutor.integration.dto.IntegrationResponse;
import org.springframework.stereotype.Component;

@Component
public class MetadataClient {

    private final DataBackendClient dataBackendClient;

    public MetadataClient(DataBackendClient dataBackendClient) {
        this.dataBackendClient = dataBackendClient;
    }

    public IntegrationResponse<String> fetchMetadata(String subjectId) {
        return dataBackendClient.get("/metadata/" + subjectId);
    }
}
