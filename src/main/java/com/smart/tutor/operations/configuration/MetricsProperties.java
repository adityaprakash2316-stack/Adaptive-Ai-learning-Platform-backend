package com.smart.tutor.operations.configuration;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "operations.metrics")
public class MetricsProperties {

    private boolean enabled = true;
    private boolean jvmMetricsEnabled = true;
    private boolean cacheMetricsEnabled = true;

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public boolean isJvmMetricsEnabled() {
        return jvmMetricsEnabled;
    }

    public void setJvmMetricsEnabled(boolean jvmMetricsEnabled) {
        this.jvmMetricsEnabled = jvmMetricsEnabled;
    }

    public boolean isCacheMetricsEnabled() {
        return cacheMetricsEnabled;
    }

    public void setCacheMetricsEnabled(boolean cacheMetricsEnabled) {
        this.cacheMetricsEnabled = cacheMetricsEnabled;
    }
}
