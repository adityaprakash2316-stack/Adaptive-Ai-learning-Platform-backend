package com.smart.tutor.data.client;

import com.smart.tutor.integration.dto.IntegrationResponse;
import org.springframework.stereotype.Component;

@Component
public class FeatureClient {

    private final DataBackendClient dataBackendClient;

    public FeatureClient(DataBackendClient dataBackendClient) {
        this.dataBackendClient = dataBackendClient;
    }

    public IntegrationResponse<String> fetchFeatureInfo(String featureName) {
        return dataBackendClient.get("/features/" + featureName);
    }

    public IntegrationResponse<String> syncFeature(String featureName, Object payload) {
        return dataBackendClient.post("/features/" + featureName + "/sync", payload);
    }
}
