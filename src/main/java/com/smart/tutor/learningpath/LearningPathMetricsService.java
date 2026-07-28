package com.smart.tutor.learningpath;

import org.springframework.stereotype.Service;

@Service
public class LearningPathMetricsService {

    private final LearningPathMetrics metrics;

    public LearningPathMetricsService(LearningPathMetrics metrics) {
        this.metrics = metrics;
    }

    public LearningPathMetrics.Snapshot snapshot() {
        return metrics.snapshot();
    }
}
