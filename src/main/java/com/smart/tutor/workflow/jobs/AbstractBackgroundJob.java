package com.smart.tutor.workflow.jobs;

import java.util.UUID;

public abstract class AbstractBackgroundJob implements BackgroundJob {

    private final String jobId = UUID.randomUUID().toString();
    private final String jobName;

    protected AbstractBackgroundJob(String jobName) {
        this.jobName = jobName;
    }

    @Override
    public String jobId() {
        return jobId;
    }

    @Override
    public String jobName() {
        return jobName;
    }
}
