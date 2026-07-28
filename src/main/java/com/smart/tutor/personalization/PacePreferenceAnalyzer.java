package com.smart.tutor.personalization;

import org.springframework.stereotype.Component;

import java.util.Objects;

@Component
public class PacePreferenceAnalyzer {

    public Result analyze(PersonalizationContext context) {
        Objects.requireNonNull(context, "context");

        double averageResponseTimeMillis = context.interactions().stream()
                .mapToLong(PersonalizationContext.InteractionSnapshot::responseTimeMillis)
                .average()
                .orElse(0.0);

        double averageCompletionPercentage = context.tutorSessions().stream()
                .mapToDouble(PersonalizationContext.TutorSessionSnapshot::completionPercentage)
                .average()
                .orElse(0.0);

        double normalizedSpeed = averageResponseTimeMillis <= 0.0 ? 0.5
                : Math.max(0.0, Math.min(1.0, 1.0 - (averageResponseTimeMillis / 60000.0)));
        double normalizedCompletion = Math.max(0.0, Math.min(1.0, averageCompletionPercentage / 100.0));
        double normalizedHintUsage = Math.max(0.0, Math.min(1.0, context.averageHintUsage() / 3.0));
        double normalizedAttempts = Math.max(0.0, Math.min(1.0, context.averageAttempts() / 3.0));

        double paceScore = (normalizedSpeed * 0.35) + (normalizedCompletion * 0.35)
                + ((1.0 - normalizedHintUsage) * 0.15) + ((1.0 - normalizedAttempts) * 0.15);

        Pace pace = pace(paceScore);
        double confidenceValue = context.interactions().isEmpty() && context.tutorSessions().isEmpty() ? 0.2
                : Math.min(1.0, 0.3 + (context.interactions().size() / 20.0));

        return new Result(pace, PersonalizationConfidence.of(confidenceValue), paceScore);
    }

    private Pace pace(double paceScore) {
        if (paceScore >= 0.66) {
            return Pace.FAST;
        }
        if (paceScore >= 0.4) {
            return Pace.MODERATE;
        }
        return Pace.SLOW;
    }

    public enum Pace { FAST, MODERATE, SLOW }

    public record Result(Pace pace, PersonalizationConfidence confidence, double paceScore) {
    }
}
