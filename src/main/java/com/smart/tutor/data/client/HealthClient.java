package com.smart.tutor.data.client;

import org.springframework.stereotype.Component;

@Component
public class HealthClient {

    private final DataBackendClient dataBackendClient;

    public HealthClient(DataBackendClient dataBackendClient) {
        this.dataBackendClient = dataBackendClient;
    }

    public boolean isMlBackendHealthy() {
        try {
            return dataBackendClient.get("/health").success();
        } catch (Exception exception) {
            return false;
        }
    }
}
