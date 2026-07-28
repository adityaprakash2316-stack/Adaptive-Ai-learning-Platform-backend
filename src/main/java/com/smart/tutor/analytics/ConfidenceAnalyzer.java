package com.smart.tutor.analytics;

import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Objects;

@Component
public class ConfidenceAnalyzer {

    private final LearningMetricCalculator calculator;

    public ConfidenceAnalyzer(LearningMetricCalculator calculator) {
        this.calculator = calculator;
    }

    public Result analyze(LearningAnalyticsContext context) {
        Objects.requireNonNull(context, "context");

        List<Double> confidenceOverTime = context.interactions().stream()
                .map(LearningAnalyticsContext.InteractionSnapshot::confidenceScore)
                .toList();

        List<Double> diagnosisConfidence = context.diagnoses().stream()
                .map(LearningAnalyticsContext.DiagnosisSnapshot::confidenceOverall)
                .toList();

        List<Double> combined = confidenceOverTime.isEmpty() ? diagnosisConfidence : confidenceOverTime;

        LearningAnalyticsTrend trend = calculator.trend("confidence", combined);
        double confidenceValue = calculator.average(combined);
        double stability = calculator.stability(combined);

        return new Result(LearningAnalyticsScore.of(confidenceValue), trend, stability);
    }

    public record Result(LearningAnalyticsScore score, LearningAnalyticsTrend trend, double stability) {
    }
}
