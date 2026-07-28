package com.smart.tutor.difficulty;

import org.springframework.stereotype.Service;

@Service
public class DifficultyMetricsService {

    private final DifficultyMetrics metrics;

    public DifficultyMetricsService(DifficultyMetrics metrics) {
        this.metrics = metrics;
    }

    public DifficultyMetrics.Snapshot snapshot() {
        return metrics.snapshot();
    }
}
