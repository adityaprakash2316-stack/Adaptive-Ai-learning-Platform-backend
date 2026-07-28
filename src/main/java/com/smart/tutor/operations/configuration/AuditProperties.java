package com.smart.tutor.operations.configuration;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "operations.audit")
public class AuditProperties {

    private boolean enabled = true;
    private int retainedRecords = 1000;

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public int getRetainedRecords() {
        return retainedRecords;
    }

    public void setRetainedRecords(int retainedRecords) {
        this.retainedRecords = retainedRecords;
    }
}
