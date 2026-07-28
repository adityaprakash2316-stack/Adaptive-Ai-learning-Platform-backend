package com.smart.tutor.operations.metrics;

public record LlmMetricsSnapshot(
        long totalPromptTokens,
        long totalCompletionTokens,
        long totalRequests) {
}
