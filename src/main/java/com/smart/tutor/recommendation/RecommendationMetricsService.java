package com.smart.tutor.recommendation;

import org.springframework.stereotype.Service;

@Service
public class RecommendationMetricsService {

    private final RecommendationMetrics metrics;

    public RecommendationMetricsService(RecommendationMetrics metrics) {
        this.metrics = metrics;
    }

    public RecommendationMetrics.Snapshot snapshot() {
        return metrics.snapshot();
    }
}
