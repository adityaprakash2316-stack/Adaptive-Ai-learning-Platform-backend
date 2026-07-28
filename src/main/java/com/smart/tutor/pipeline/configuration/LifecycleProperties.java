package com.smart.tutor.pipeline.configuration;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "pipeline.lifecycle")
public class LifecycleProperties {

    private boolean autoRecoveryEnabled = true;
    private int maxRecoveryAttempts = 3;

    public boolean isAutoRecoveryEnabled() {
        return autoRecoveryEnabled;
    }

    public void setAutoRecoveryEnabled(boolean autoRecoveryEnabled) {
        this.autoRecoveryEnabled = autoRecoveryEnabled;
    }

    public int getMaxRecoveryAttempts() {
        return maxRecoveryAttempts;
    }

    public void setMaxRecoveryAttempts(int maxRecoveryAttempts) {
        this.maxRecoveryAttempts = maxRecoveryAttempts;
    }
}
