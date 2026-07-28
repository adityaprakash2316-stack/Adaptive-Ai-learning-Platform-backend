package com.smart.tutor.workflow.configuration;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "workflow.maintenance")
public class MaintenanceProperties {

    private boolean enabled = true;
    private String temporaryFileDirectory = System.getProperty("java.io.tmpdir");
    private long temporaryFileMaxAgeMs = 86_400_000L;

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public String getTemporaryFileDirectory() {
        return temporaryFileDirectory;
    }

    public void setTemporaryFileDirectory(String temporaryFileDirectory) {
        this.temporaryFileDirectory = temporaryFileDirectory;
    }

    public long getTemporaryFileMaxAgeMs() {
        return temporaryFileMaxAgeMs;
    }

    public void setTemporaryFileMaxAgeMs(long temporaryFileMaxAgeMs) {
        this.temporaryFileMaxAgeMs = temporaryFileMaxAgeMs;
    }
}
