package com.smart.tutor.difficulty;

import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Objects;

@Component
public class LearningPaceEvaluator {

    private static final int HIGH_ATTEMPT_THRESHOLD = 2;
    private static final double ATTEMPT_PENALTY = 0.15;
    private static final double SLOW_UPPER_BOUND = 0.4;
    private static final double FAST_LOWER_BOUND = 0.7;

    public Result evaluate(DifficultyContext context) {
        Objects.requireNonNull(context, "context");

        double avgAttempts = averageAttempts(context.interactions());
        double combined = (context.analyticsVelocityValue() + context.analyticsAccuracyValue()) / 2.0;
        if (avgAttempts > HIGH_ATTEMPT_THRESHOLD) {
            combined -= ATTEMPT_PENALTY;
        }
        combined = Math.max(0.0, Math.min(1.0, combined));

        Pace pace;
        if (combined < SLOW_UPPER_BOUND) {
            pace = Pace.TOO_SLOW;
        } else if (combined < FAST_LOWER_BOUND) {
            pace = Pace.ON_PACE;
        } else {
            pace = Pace.TOO_FAST;
        }

        double confidenceValue = context.interactions().isEmpty()
                ? 0.3 : Math.min(1.0, 0.4 + context.interactions().size() * 0.05);

        String reason = "Learning velocity band " + context.analyticsVelocityBand()
                + " with accuracy band " + context.analyticsAccuracyBand()
                + " and average attempts " + String.format("%.2f", avgAttempts)
                + " indicates pace " + pace + ".";

        return new Result(pace, DifficultyScore.of(combined), DifficultyConfidence.of(confidenceValue), reason);
    }

    private double averageAttempts(List<DifficultyContext.InteractionSnapshot> interactions) {
        if (interactions.isEmpty()) {
            return 1.0;
        }
        return interactions.stream().mapToInt(DifficultyContext.InteractionSnapshot::attemptNumber)
                .average().orElse(1.0);
    }

    public enum Pace { TOO_SLOW, ON_PACE, TOO_FAST }

    public record Result(Pace pace, DifficultyScore paceScore, DifficultyConfidence confidence, String reason) {
        public Result {
            Objects.requireNonNull(pace, "pace");
            Objects.requireNonNull(paceScore, "paceScore");
            Objects.requireNonNull(confidence, "confidence");
            Objects.requireNonNull(reason, "reason");
        }
    }
}
