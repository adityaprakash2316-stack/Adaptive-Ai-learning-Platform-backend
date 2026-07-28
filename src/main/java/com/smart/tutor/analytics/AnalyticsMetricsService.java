package com.smart.tutor.analytics;

import org.springframework.stereotype.Service;

@Service
public class AnalyticsMetricsService {

    private final LearningMetrics metrics;

    public AnalyticsMetricsService(LearningMetrics metrics) {
        this.metrics = metrics;
    }

    public LearningMetrics.Snapshot snapshot() {
        return metrics.snapshot();
    }
}
