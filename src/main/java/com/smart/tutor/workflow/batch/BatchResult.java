package com.smart.tutor.workflow.batch;

import java.time.Instant;

public record BatchResult(
        String batchId,
        int processedCount,
        int failedCount,
        Instant completedAt) {
}
