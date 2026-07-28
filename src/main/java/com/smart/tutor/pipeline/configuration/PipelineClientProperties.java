package com.smart.tutor.pipeline.configuration;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "pipeline.client")
public class PipelineClientProperties {

    private String mlBackendServiceId = "ml-pipeline-backend";
    private String mlBackendBaseUrl = "http://localhost:8500";
    private String basePath = "/api/pipelines";

    public String getMlBackendBaseUrl() {
        return mlBackendBaseUrl;
    }

    public void setMlBackendBaseUrl(String mlBackendBaseUrl) {
        this.mlBackendBaseUrl = mlBackendBaseUrl;
    }

    public String getMlBackendServiceId() {
        return mlBackendServiceId;
    }

    public void setMlBackendServiceId(String mlBackendServiceId) {
        this.mlBackendServiceId = mlBackendServiceId;
    }

    public String getBasePath() {
        return basePath;
    }

    public void setBasePath(String basePath) {
        this.basePath = basePath;
    }
}
