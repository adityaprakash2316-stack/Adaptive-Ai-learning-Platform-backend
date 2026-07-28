package com.smart.tutor.data.client;

import com.smart.tutor.integration.dto.IntegrationResponse;
import org.springframework.stereotype.Component;

@Component
public class DatasetClient {

    private final DataBackendClient dataBackendClient;

    public DatasetClient(DataBackendClient dataBackendClient) {
        this.dataBackendClient = dataBackendClient;
    }

    public IntegrationResponse<String> fetchDatasetInfo(String datasetId) {
        return dataBackendClient.get("/datasets/" + datasetId);
    }

    public IntegrationResponse<String> syncDataset(String datasetId, Object payload) {
        return dataBackendClient.post("/datasets/" + datasetId + "/sync", payload);
    }
}
