package com.smart.tutor.data.configuration;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "data.client")
public class DataClientProperties {

    private String mlBackendServiceId = "ml-data-backend";
    private String mlBackendBaseUrl = "http://localhost:8600";
    private String basePath = "/api/data";

    public String getMlBackendServiceId() {
        return mlBackendServiceId;
    }

    public void setMlBackendServiceId(String mlBackendServiceId) {
        this.mlBackendServiceId = mlBackendServiceId;
    }

    public String getMlBackendBaseUrl() {
        return mlBackendBaseUrl;
    }

    public void setMlBackendBaseUrl(String mlBackendBaseUrl) {
        this.mlBackendBaseUrl = mlBackendBaseUrl;
    }

    public String getBasePath() {
        return basePath;
    }

    public void setBasePath(String basePath) {
        this.basePath = basePath;
    }
}
