package com.smart.tutor.analytics;

import org.springframework.stereotype.Component;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@Component
public class MasteryProgressAnalyzer {

    private final LearningMetricCalculator calculator;

    public MasteryProgressAnalyzer(LearningMetricCalculator calculator) {
        this.calculator = calculator;
    }

    public Result analyze(LearningAnalyticsContext context) {
        Objects.requireNonNull(context, "context");

        List<Double> masteryOverTime = context.behaviorTimeline().stream()
                .map(LearningAnalyticsContext.BehaviorSnapshot::masteryScore)
                .filter(Objects::nonNull)
                .toList();

        List<Double> adaptationPerformance = context.adaptations().stream()
                .map(LearningAnalyticsContext.AdaptationSnapshot::overallSessionPerformance)
                .toList();

        List<Double> combined = masteryOverTime.isEmpty() ? adaptationPerformance : masteryOverTime;

        LearningAnalyticsTrend trend = calculator.trend("masteryProgress", combined);
        double masteryValue = calculator.average(combined);

        Map<String, Double> conceptMastery = new LinkedHashMap<>();
        for (String concept : context.strongConcepts()) {
            conceptMastery.put(concept, 0.8);
        }
        for (String concept : context.weakConcepts()) {
            conceptMastery.put(concept, 0.3);
        }

        return new Result(LearningAnalyticsScore.of(masteryValue), trend, conceptMastery);
    }

    public record Result(LearningAnalyticsScore score, LearningAnalyticsTrend trend,
                          Map<String, Double> conceptMastery) {
    }
}
