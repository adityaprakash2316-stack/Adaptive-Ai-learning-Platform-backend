package com.smart.tutor.operations.metrics;

public record DatabaseMetricsSnapshot(
        long activeConnections,
        long idleConnections,
        long totalQueries) {
}
