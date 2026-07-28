package com.smart.tutor.operations.configuration;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "operations.health")
public class HealthProperties {

    private boolean readinessEnabled = true;
    private boolean livenessEnabled = true;

    public boolean isReadinessEnabled() {
        return readinessEnabled;
    }

    public void setReadinessEnabled(boolean readinessEnabled) {
        this.readinessEnabled = readinessEnabled;
    }

    public boolean isLivenessEnabled() {
        return livenessEnabled;
    }

    public void setLivenessEnabled(boolean livenessEnabled) {
        this.livenessEnabled = livenessEnabled;
    }
}
