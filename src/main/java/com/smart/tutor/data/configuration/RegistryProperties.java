package com.smart.tutor.data.configuration;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "data.registry")
public class RegistryProperties {

    private int maxDatasets = 500;
    private int maxFeatures = 1000;

    public int getMaxDatasets() {
        return maxDatasets;
    }

    public void setMaxDatasets(int maxDatasets) {
        this.maxDatasets = maxDatasets;
    }

    public int getMaxFeatures() {
        return maxFeatures;
    }

    public void setMaxFeatures(int maxFeatures) {
        this.maxFeatures = maxFeatures;
    }
}
