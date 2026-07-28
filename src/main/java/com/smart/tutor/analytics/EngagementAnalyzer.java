package com.smart.tutor.analytics;

import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Objects;

@Component
public class EngagementAnalyzer {

    private final LearningMetricCalculator calculator;

    public EngagementAnalyzer(LearningMetricCalculator calculator) {
        this.calculator = calculator;
    }

    public Result analyze(LearningAnalyticsContext context) {
        Objects.requireNonNull(context, "context");

        List<Double> engagementOverTime = context.interactions().stream()
                .map(LearningAnalyticsContext.InteractionSnapshot::engagementScore)
                .toList();

        List<java.time.LocalDateTime> sessionTimestamps = context.tutorSessions().stream()
                .map(LearningAnalyticsContext.TutorSessionSnapshot::startedAt)
                .filter(Objects::nonNull)
                .toList();

        LearningAnalyticsTrend trend = calculator.trend("engagement", engagementOverTime);
        double consistency = calculator.sessionConsistency(sessionTimestamps);
        double engagementValue = (calculator.average(engagementOverTime) * 0.7) + (consistency * 0.3);

        return new Result(LearningAnalyticsScore.of(engagementValue), trend, consistency);
    }

    public record Result(LearningAnalyticsScore score, LearningAnalyticsTrend trend, double sessionConsistency) {
    }
}
