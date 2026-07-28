package com.smart.tutor.operations.monitoring;

import java.time.Instant;

public record BackgroundTaskStatus(
        String taskName,
        Instant lastRunAt,
        boolean lastRunSuccess,
        long lastRunDurationMs) {
}
