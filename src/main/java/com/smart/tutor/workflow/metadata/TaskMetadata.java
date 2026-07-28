package com.smart.tutor.workflow.metadata;

import java.time.Instant;

public record TaskMetadata(
        String taskId,
        String taskName,
        Instant createdAt) {

    public static TaskMetadata of(String taskName) {
        return new TaskMetadata(java.util.UUID.randomUUID().toString(), taskName, Instant.now());
    }
}
