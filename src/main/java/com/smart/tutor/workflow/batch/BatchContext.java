package com.smart.tutor.workflow.batch;

public record BatchContext(
        String batchId,
        int chunkSize) {
}
