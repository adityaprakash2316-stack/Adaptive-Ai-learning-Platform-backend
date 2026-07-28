package com.smart.tutor.reflection;

import org.springframework.stereotype.Component;

import java.util.Objects;

@Component
public class LearningEffectivenessEvaluator {

    public Result evaluate(ReflectionContext context) {
        Objects.requireNonNull(context, "context");

        double retention = clamp01(context.studentProfile().memoryRetentionScore() > 0.0
                ? context.studentProfile().memoryRetentionScore()
                : 1.0 - context.studentProfile().forgettingRate());

        double knowledgeGrowth = clamp01(0.5 + context.studentProfile().masteryTrend());
        double confidenceGrowth = clamp01(0.5 + context.studentProfile().confidenceTrend());

        double effectiveness = (retention + knowledgeGrowth + confidenceGrowth) / 3.0;

        String notes = "Retention of " + String.format("%.3f", retention)
                + ", knowledge growth signal of " + String.format("%.3f", knowledgeGrowth)
                + ", confidence growth signal of " + String.format("%.3f", confidenceGrowth) + ".";

        return new Result(ReflectionScore.of(effectiveness), retention, knowledgeGrowth, confidenceGrowth, notes);
    }

    private double clamp01(double value) {
        return Math.max(0.0, Math.min(1.0, value));
    }

    public record Result(ReflectionScore effectivenessScore, double retention, double knowledgeGrowth,
                          double confidenceGrowth, String notes) {
        public Result {
            Objects.requireNonNull(effectivenessScore, "effectivenessScore");
            Objects.requireNonNull(notes, "notes");
        }
    }
}
