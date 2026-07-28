package com.smart.tutor.analytics;

import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Objects;

@Component
public class AccuracyAnalyzer {

    private final LearningMetricCalculator calculator;

    public AccuracyAnalyzer(LearningMetricCalculator calculator) {
        this.calculator = calculator;
    }

    public Result analyze(LearningAnalyticsContext context) {
        Objects.requireNonNull(context, "context");

        List<Double> accuracyOverTime = context.interactions().stream()
                .map(LearningAnalyticsContext.InteractionSnapshot::accuracyScore)
                .toList();

        long correctCount = context.interactions().stream()
                .filter(i -> "CORRECT".equalsIgnoreCase(i.correctness()))
                .count();
        double correctRate = context.interactions().isEmpty() ? 0.0
                : (double) correctCount / context.interactions().size();

        LearningAnalyticsTrend trend = calculator.trend("accuracy", accuracyOverTime);
        double accuracyValue = (calculator.average(accuracyOverTime) * 0.6) + (correctRate * 0.4);

        return new Result(LearningAnalyticsScore.of(accuracyValue), trend, correctRate);
    }

    public record Result(LearningAnalyticsScore score, LearningAnalyticsTrend trend, double correctRate) {
    }
}
