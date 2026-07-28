package com.smart.tutor.analytics;

import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Objects;

@Component
public class LearningVelocityAnalyzer {

    private final LearningMetricCalculator calculator;

    public LearningVelocityAnalyzer(LearningMetricCalculator calculator) {
        this.calculator = calculator;
    }

    public Result analyze(LearningAnalyticsContext context) {
        Objects.requireNonNull(context, "context");

        List<Double> accuracyOverTime = context.interactions().stream()
                .map(LearningAnalyticsContext.InteractionSnapshot::accuracyScore)
                .toList();

        int sessionCount = context.tutorSessions().size();
        int interactionCount = context.interactions().size();
        double interactionsPerSession = sessionCount == 0 ? 0.0 : (double) interactionCount / sessionCount;
        double normalizedPace = Math.min(1.0, interactionsPerSession / 10.0);

        LearningAnalyticsTrend trend = calculator.trend("learningVelocity", accuracyOverTime);
        double velocityValue = (normalizedPace * 0.5) + (Math.max(0.0, trend.changeMagnitude()) * 0.5) + 0.25;

        return new Result(LearningAnalyticsScore.of(velocityValue), trend, interactionsPerSession);
    }

    public record Result(LearningAnalyticsScore score, LearningAnalyticsTrend trend, double interactionsPerSession) {
    }
}
