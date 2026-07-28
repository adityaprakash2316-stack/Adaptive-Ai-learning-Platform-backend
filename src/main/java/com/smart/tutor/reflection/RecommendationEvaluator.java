package com.smart.tutor.reflection;

import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Objects;

@Component
public class RecommendationEvaluator {

    public Result evaluate(ReflectionContext context) {
        Objects.requireNonNull(context, "context");

        List<ReflectionContext.FeedbackSnapshot> feedback = context.feedbackEntries();
        double earlyPerformance = averagePerformance(firstHalf(feedback));
        double latePerformance = averagePerformance(secondHalf(feedback));
        double performanceDelta = latePerformance - earlyPerformance;

        double confidenceComponent = context.recommendationResult().confidence().value();
        double scoreComponent = context.recommendationResult().score().value();
        double trendComponent = Math.max(0.0, Math.min(1.0, 0.5 + performanceDelta));

        double effectiveness = (confidenceComponent + scoreComponent + trendComponent) / 3.0;
        boolean helped = performanceDelta >= 0.0;

        String notes = "Recommendation priority " + context.recommendationResult().priority()
                + " with performance trend of " + String.format("%.3f", performanceDelta)
                + " across " + feedback.size() + " feedback entries.";

        return new Result(ReflectionScore.of(effectiveness), helped, notes);
    }

    private List<ReflectionContext.FeedbackSnapshot> firstHalf(List<ReflectionContext.FeedbackSnapshot> feedback) {
        if (feedback.isEmpty()) {
            return List.of();
        }
        int midpoint = Math.max(1, feedback.size() / 2);
        return feedback.subList(0, midpoint);
    }

    private List<ReflectionContext.FeedbackSnapshot> secondHalf(List<ReflectionContext.FeedbackSnapshot> feedback) {
        if (feedback.isEmpty()) {
            return List.of();
        }
        int midpoint = feedback.size() / 2;
        return feedback.subList(midpoint, feedback.size());
    }

    private double averagePerformance(List<ReflectionContext.FeedbackSnapshot> feedback) {
        return feedback.stream()
                .mapToDouble(ReflectionContext.FeedbackSnapshot::currentSessionPerformance)
                .average()
                .orElse(0.5);
    }

    public record Result(ReflectionScore effectiveness, boolean recommendationsHelped, String notes) {
        public Result {
            Objects.requireNonNull(effectiveness, "effectiveness");
            Objects.requireNonNull(notes, "notes");
        }
    }
}
