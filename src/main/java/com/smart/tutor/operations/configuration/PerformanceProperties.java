package com.smart.tutor.operations.configuration;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "operations.performance")
public class PerformanceProperties {

    private long slowExecutionThresholdMs = 1000L;
    private boolean profilingEnabled = true;

    public long getSlowExecutionThresholdMs() {
        return slowExecutionThresholdMs;
    }

    public void setSlowExecutionThresholdMs(long slowExecutionThresholdMs) {
        this.slowExecutionThresholdMs = slowExecutionThresholdMs;
    }

    public boolean isProfilingEnabled() {
        return profilingEnabled;
    }

    public void setProfilingEnabled(boolean profilingEnabled) {
        this.profilingEnabled = profilingEnabled;
    }
}
