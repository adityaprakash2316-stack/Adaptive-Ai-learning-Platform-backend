package com.smart.tutor.educationalintelligence.metrics;

import org.springframework.stereotype.Service;

@Service
public class EducationalIntelligenceMetricsService {

    private final EducationalIntelligenceMetrics metrics;

    public EducationalIntelligenceMetricsService(EducationalIntelligenceMetrics metrics) {
        this.metrics = metrics;
    }

    public EducationalIntelligenceMetrics.Snapshot snapshot() {
        return metrics.snapshot();
    }
}
