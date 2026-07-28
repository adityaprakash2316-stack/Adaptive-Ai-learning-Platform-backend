package com.smart.tutor.difficulty;

import org.springframework.stereotype.Component;

@Component
public class DifficultyPolicy {

    private static final double VERY_EASY_UPPER_BOUND = 0.15;
    private static final double EASY_UPPER_BOUND = 0.35;
    private static final double MODERATE_UPPER_BOUND = 0.55;
    private static final double MODERATELY_CHALLENGING_UPPER_BOUND = 0.7;
    private static final double CHALLENGING_UPPER_BOUND = 0.85;

    public DifficultyLevel levelFor(double challengeScoreValue) {
        double clamped = Math.max(0.0, Math.min(1.0, challengeScoreValue));
        if (clamped < VERY_EASY_UPPER_BOUND) {
            return DifficultyLevel.VERY_EASY;
        }
        if (clamped < EASY_UPPER_BOUND) {
            return DifficultyLevel.EASY;
        }
        if (clamped < MODERATE_UPPER_BOUND) {
            return DifficultyLevel.MODERATE;
        }
        if (clamped < MODERATELY_CHALLENGING_UPPER_BOUND) {
            return DifficultyLevel.MODERATELY_CHALLENGING;
        }
        if (clamped < CHALLENGING_UPPER_BOUND) {
            return DifficultyLevel.CHALLENGING;
        }
        return DifficultyLevel.ADVANCED;
    }

    public DifficultyLevel stepUp(DifficultyLevel level) {
        DifficultyLevel[] levels = DifficultyLevel.values();
        int nextOrdinal = Math.min(levels.length - 1, level.ordinal() + 1);
        return levels[nextOrdinal];
    }

    public DifficultyLevel stepDown(DifficultyLevel level) {
        DifficultyLevel[] levels = DifficultyLevel.values();
        int previousOrdinal = Math.max(0, level.ordinal() - 1);
        return levels[previousOrdinal];
    }
}
