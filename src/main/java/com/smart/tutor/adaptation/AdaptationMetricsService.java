package com.smart.tutor.adaptation;

import org.springframework.stereotype.Service;

@Service
public class AdaptationMetricsService {

    private final AdaptationMetrics metrics;
    private final AdaptationHistoryService historyService;

    public AdaptationMetricsService(AdaptationMetrics metrics, AdaptationHistoryService historyService) {
        this.metrics = metrics;
        this.historyService = historyService;
    }

    public AdaptationMetrics.AdaptationMetricsSnapshot metrics() {
        return metrics.snapshot();
    }

    public AdaptationStatistics statistics() {
        return historyService.statistics();
    }
}
