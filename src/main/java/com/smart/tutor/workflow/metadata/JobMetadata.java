package com.smart.tutor.workflow.metadata;

import java.time.Instant;

public record JobMetadata(
        String jobId,
        String jobName,
        String jobType,
        Instant createdAt) {

    public static JobMetadata of(String jobName, String jobType) {
        return new JobMetadata(java.util.UUID.randomUUID().toString(), jobName, jobType, Instant.now());
    }
}
