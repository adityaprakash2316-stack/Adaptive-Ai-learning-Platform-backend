package com.smart.tutor.reflection;

import org.springframework.stereotype.Service;

@Service
public class ReflectionMetricsService {

    private final ReflectionMetrics metrics;

    public ReflectionMetricsService(ReflectionMetrics metrics) {
        this.metrics = metrics;
    }

    public ReflectionMetrics.Snapshot snapshot() {
        return metrics.snapshot();
    }
}
