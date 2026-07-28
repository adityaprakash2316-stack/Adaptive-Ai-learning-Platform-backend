package com.smart.tutor.workflow.configuration;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "workflow.batch")
public class BatchProperties {

    private int chunkSize = 50;
    private boolean continueOnItemFailure = true;

    public int getChunkSize() {
        return chunkSize;
    }

    public void setChunkSize(int chunkSize) {
        this.chunkSize = chunkSize;
    }

    public boolean isContinueOnItemFailure() {
        return continueOnItemFailure;
    }

    public void setContinueOnItemFailure(boolean continueOnItemFailure) {
        this.continueOnItemFailure = continueOnItemFailure;
    }
}
