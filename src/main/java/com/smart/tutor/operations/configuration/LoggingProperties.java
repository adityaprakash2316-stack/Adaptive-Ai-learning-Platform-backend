package com.smart.tutor.operations.configuration;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "operations.logging")
public class LoggingProperties {

    private boolean jsonLoggingEnabled = true;
    private boolean performanceLoggingEnabled = true;

    public boolean isJsonLoggingEnabled() {
        return jsonLoggingEnabled;
    }

    public void setJsonLoggingEnabled(boolean jsonLoggingEnabled) {
        this.jsonLoggingEnabled = jsonLoggingEnabled;
    }

    public boolean isPerformanceLoggingEnabled() {
        return performanceLoggingEnabled;
    }

    public void setPerformanceLoggingEnabled(boolean performanceLoggingEnabled) {
        this.performanceLoggingEnabled = performanceLoggingEnabled;
    }
}
