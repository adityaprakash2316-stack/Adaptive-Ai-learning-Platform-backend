package com.smart.tutor.adaptation;

import com.smart.tutor.model.AdaptationHistory;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;

@Service
public class AdaptationService {

    private final ContinuousAdaptationEngine engine;
    private final AdaptationFactory factory;
    private final AdaptationHistoryService historyService;
    private final AdaptationMetrics metrics;

    public AdaptationService(ContinuousAdaptationEngine engine, AdaptationFactory factory,
                              AdaptationHistoryService historyService, AdaptationMetrics metrics) {
        this.engine = engine;
        this.factory = factory;
        this.historyService = historyService;
        this.metrics = metrics;
    }

    public AdaptationResult update(AdaptationContext context) {
        Objects.requireNonNull(context, "context");

        ContinuousAdaptationEngine.Outcome outcome = engine.adapt(context);
        AdaptationResult result = factory.build(context, outcome);

        historyService.record(context, result);

        metrics.recordAdaptationApplied(
                outcome.profile().state(),
                outcome.profile().overallSessionPerformance(),
                outcome.graphChanges().conceptsReinforced().size(),
                outcome.graphChanges().conceptsFlaggedWeak().size());

        return result;
    }

    public List<AdaptationHistory> historyForStudent(Long studentId) {
        return historyService.forStudent(studentId);
    }

    public AdaptationMetrics.AdaptationMetricsSnapshot metricsSnapshot() {
        return metrics.snapshot();
    }

    public AdaptationStatistics statistics() {
        return historyService.statistics();
    }
}
