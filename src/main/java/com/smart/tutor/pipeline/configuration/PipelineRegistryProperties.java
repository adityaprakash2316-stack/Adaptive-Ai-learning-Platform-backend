package com.smart.tutor.pipeline.configuration;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "pipeline.registry")
public class PipelineRegistryProperties {

    private int maxRegisteredPipelines = 200;

    public int getMaxRegisteredPipelines() {
        return maxRegisteredPipelines;
    }

    public void setMaxRegisteredPipelines(int maxRegisteredPipelines) {
        this.maxRegisteredPipelines = maxRegisteredPipelines;
    }
}
