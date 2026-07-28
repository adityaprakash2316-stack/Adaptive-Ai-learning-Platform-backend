package com.smart.tutor.workflow.tasks;

import java.time.Instant;

public record TaskResult(
        String taskId,
        boolean success,
        Object payload,
        String errorMessage,
        Instant completedAt) {

    public static TaskResult success(String taskId, Object payload) {
        return new TaskResult(taskId, true, payload, null, Instant.now());
    }

    public static TaskResult failure(String taskId, String errorMessage) {
        return new TaskResult(taskId, false, null, errorMessage, Instant.now());
    }
}
