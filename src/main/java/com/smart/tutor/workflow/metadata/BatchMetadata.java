package com.smart.tutor.workflow.metadata;

import java.time.Instant;

public record BatchMetadata(
        String batchId,
        String batchName,
        int itemCount,
        Instant startedAt) {
}
