package com.smart.tutor.integration.properties;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "integration")
public class IntegrationProperties {

    private boolean enabled = true;
    private String defaultCorrelationHeader = "X-Correlation-Id";

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public String getDefaultCorrelationHeader() {
        return defaultCorrelationHeader;
    }

    public void setDefaultCorrelationHeader(String defaultCorrelationHeader) {
        this.defaultCorrelationHeader = defaultCorrelationHeader;
    }
}
