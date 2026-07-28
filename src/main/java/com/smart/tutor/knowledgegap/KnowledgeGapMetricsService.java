package com.smart.tutor.knowledgegap;

import org.springframework.stereotype.Service;

@Service
public class KnowledgeGapMetricsService {

    private final KnowledgeGapMetrics metrics;

    public KnowledgeGapMetricsService(KnowledgeGapMetrics metrics) {
        this.metrics = metrics;
    }

    public KnowledgeGapMetrics.Snapshot snapshot() {
        return metrics.snapshot();
    }
}
