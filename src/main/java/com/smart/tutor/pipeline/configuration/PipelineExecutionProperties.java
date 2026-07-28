package com.smart.tutor.pipeline.configuration;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.Duration;

@ConfigurationProperties(prefix = "pipeline.execution")
public class PipelineExecutionProperties {

    private Duration executionTimeout = Duration.ofSeconds(30);
    private boolean asyncByDefault = true;

    public Duration getExecutionTimeout() {
        return executionTimeout;
    }

    public void setExecutionTimeout(Duration executionTimeout) {
        this.executionTimeout = executionTimeout;
    }

    public boolean isAsyncByDefault() {
        return asyncByDefault;
    }

    public void setAsyncByDefault(boolean asyncByDefault) {
        this.asyncByDefault = asyncByDefault;
    }
}
