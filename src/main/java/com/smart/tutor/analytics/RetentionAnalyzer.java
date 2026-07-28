package com.smart.tutor.analytics;

import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Objects;

@Component
public class RetentionAnalyzer {

    private final LearningMetricCalculator calculator;

    public RetentionAnalyzer(LearningMetricCalculator calculator) {
        this.calculator = calculator;
    }

    public Result analyze(LearningAnalyticsContext context) {
        Objects.requireNonNull(context, "context");

        long strongRetentionCount = context.diagnoses().stream()
                .filter(d -> d.retentionStatus() != null && d.retentionStatus().toUpperCase().contains("STRONG"))
                .count();
        double retentionRate = context.diagnoses().isEmpty() ? 0.0
                : (double) strongRetentionCount / context.diagnoses().size();

        List<Double> completionOverTime = context.tutorSessions().stream()
                .map(LearningAnalyticsContext.TutorSessionSnapshot::completionPercentage)
                .map(p -> p / 100.0)
                .toList();

        LearningAnalyticsTrend trend = calculator.trend("retention", completionOverTime);

        double revisionFrequency = calculator.revisionFrequency(context.weakConcepts(), context.adaptations().stream()
                .flatMap(a -> a.improvementAreas().stream())
                .toList());

        double retentionValue = (retentionRate * 0.6) + ((1.0 - revisionFrequency) * 0.4);

        return new Result(LearningAnalyticsScore.of(retentionValue), trend, revisionFrequency);
    }

    public record Result(LearningAnalyticsScore score, LearningAnalyticsTrend trend, double revisionFrequency) {
    }
}
