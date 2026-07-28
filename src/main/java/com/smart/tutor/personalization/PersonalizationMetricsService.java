package com.smart.tutor.personalization;

import org.springframework.stereotype.Service;

@Service
public class PersonalizationMetricsService {

    private final PersonalizationMetrics metrics;

    public PersonalizationMetricsService(PersonalizationMetrics metrics) {
        this.metrics = metrics;
    }

    public PersonalizationMetrics.Snapshot snapshot() {
        return metrics.snapshot();
    }
}
