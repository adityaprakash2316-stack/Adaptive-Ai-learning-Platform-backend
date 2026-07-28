package com.smart.tutor.workflow.jobs;

public interface BackgroundJob {

    String jobId();

    String jobName();

    void run();
}
