package com.smart.tutor.difficulty;

import java.util.List;
import java.util.Objects;

public record DifficultyRecommendation(
        DifficultyLevel level,
        DifficultyScore challengeScore,
        DifficultyConfidence confidence,
        List<DifficultyAdjustment> adjustments,
        String explanation) {

    public DifficultyRecommendation {
        Objects.requireNonNull(level, "level");
        Objects.requireNonNull(challengeScore, "challengeScore");
        Objects.requireNonNull(confidence, "confidence");
        Objects.requireNonNull(explanation, "explanation");
        if (explanation.isBlank()) {
            throw new IllegalArgumentException("explanation must not be blank");
        }
        adjustments = adjustments == null ? List.of() : List.copyOf(adjustments);
    }

    public static DifficultyRecommendation of(DifficultyLevel level, DifficultyScore challengeScore,
                                               DifficultyConfidence confidence, List<DifficultyAdjustment> adjustments,
                                               String explanation) {
        return new DifficultyRecommendation(level, challengeScore, confidence, adjustments, explanation);
    }
}
