package com.smart.tutor.reflection;

import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Objects;

@Component
public class StudentProgressEvaluator {

    public Result evaluate(ReflectionContext context) {
        Objects.requireNonNull(context, "context");

        List<ReflectionContext.InteractionSnapshot> interactions = context.interactions();
        double earlyEngagement = averageEngagement(firstHalf(interactions));
        double lateEngagement = averageEngagement(secondHalf(interactions));
        double engagementGrowth = lateEngagement - earlyEngagement;

        double sessionConsistency = sessionConsistency(context.tutorSessions());

        double learningVelocityImprovement = Math.max(0.0, Math.min(1.0,
                0.5 + context.studentProfile().masteryTrend()));

        double progressValue = (clamp01(0.5 + engagementGrowth) + sessionConsistency + learningVelocityImprovement)
                / 3.0;

        String notes = "Engagement growth of " + String.format("%.3f", engagementGrowth)
                + ", session consistency of " + String.format("%.3f", sessionConsistency)
                + ", learning velocity improvement signal of " + String.format("%.3f", learningVelocityImprovement)
                + ".";

        return new Result(ReflectionScore.of(progressValue), engagementGrowth, sessionConsistency,
                learningVelocityImprovement, notes);
    }

    private List<ReflectionContext.InteractionSnapshot> firstHalf(List<ReflectionContext.InteractionSnapshot> list) {
        if (list.isEmpty()) {
            return List.of();
        }
        int midpoint = Math.max(1, list.size() / 2);
        return list.subList(0, midpoint);
    }

    private List<ReflectionContext.InteractionSnapshot> secondHalf(List<ReflectionContext.InteractionSnapshot> list) {
        if (list.isEmpty()) {
            return List.of();
        }
        int midpoint = list.size() / 2;
        return list.subList(midpoint, list.size());
    }

    private double averageEngagement(List<ReflectionContext.InteractionSnapshot> list) {
        return list.stream()
                .mapToDouble(ReflectionContext.InteractionSnapshot::engagementScore)
                .average()
                .orElse(0.5);
    }

    private double sessionConsistency(List<ReflectionContext.TutorSessionSnapshot> sessions) {
        if (sessions.size() < 2) {
            return sessions.isEmpty() ? 0.0 : 0.5;
        }
        double averageCompletion = sessions.stream()
                .mapToDouble(ReflectionContext.TutorSessionSnapshot::completionPercentage)
                .average()
                .orElse(0.0);
        double variance = sessions.stream()
                .mapToDouble(s -> Math.pow(s.completionPercentage() - averageCompletion, 2))
                .average()
                .orElse(0.0);
        double normalizedDeviation = Math.sqrt(variance) / 100.0;
        return clamp01(1.0 - normalizedDeviation);
    }

    private double clamp01(double value) {
        return Math.max(0.0, Math.min(1.0, value));
    }

    public record Result(ReflectionScore progressScore, double engagementGrowth, double sessionConsistency,
                          double learningVelocityImprovement, String notes) {
        public Result {
            Objects.requireNonNull(progressScore, "progressScore");
            Objects.requireNonNull(notes, "notes");
        }
    }
}
