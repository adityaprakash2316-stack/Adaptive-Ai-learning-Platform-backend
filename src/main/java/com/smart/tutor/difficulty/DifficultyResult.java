package com.smart.tutor.difficulty;

import java.util.Objects;

public record DifficultyResult(DifficultyRecommendation recommendation) {
    public DifficultyResult {
        Objects.requireNonNull(recommendation, "recommendation");
    }
}
