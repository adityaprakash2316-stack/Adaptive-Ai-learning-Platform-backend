package com.smart.tutor.operations.reporting;

import com.smart.tutor.operations.metrics.MetricSnapshot;

import java.time.Instant;

public record MetricReport(
        MetricSnapshot metricSnapshot,
        Instant generatedAt) {
}
