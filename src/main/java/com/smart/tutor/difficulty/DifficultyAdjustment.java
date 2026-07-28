package com.smart.tutor.difficulty;

import java.util.Objects;

public record DifficultyAdjustment(Source source, Direction direction, double weight, String reason) {

    public DifficultyAdjustment {
        Objects.requireNonNull(source, "source");
        Objects.requireNonNull(direction, "direction");
        Objects.requireNonNull(reason, "reason");
        if (reason.isBlank()) {
            throw new IllegalArgumentException("reason must not be blank");
        }
        weight = Math.max(0.0, Math.min(1.0, weight));
    }

    public static DifficultyAdjustment of(Source source, Direction direction, double weight, String reason) {
        return new DifficultyAdjustment(source, direction, weight, reason);
    }

    public enum Source { LEARNING_PACE, CHALLENGE_LEVEL, MASTERY_THRESHOLD }

    public enum Direction { INCREASE, DECREASE, MAINTAIN }
}
