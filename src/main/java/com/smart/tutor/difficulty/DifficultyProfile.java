package com.smart.tutor.difficulty;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

public record DifficultyProfile(
        String difficultyId,
        Long studentId,
        DifficultyLevel recommendedDifficulty,
        DifficultyScore challengeScore,
        DifficultyConfidence confidence,
        String explanation,
        List<String> supportingFactors,
        DifficultySummary adaptationSummary,
        LocalDateTime timestamp) {

    public DifficultyProfile {
        Objects.requireNonNull(difficultyId, "difficultyId");
        Objects.requireNonNull(studentId, "studentId");
        Objects.requireNonNull(recommendedDifficulty, "recommendedDifficulty");
        Objects.requireNonNull(challengeScore, "challengeScore");
        Objects.requireNonNull(confidence, "confidence");
        Objects.requireNonNull(explanation, "explanation");
        Objects.requireNonNull(adaptationSummary, "adaptationSummary");
        Objects.requireNonNull(timestamp, "timestamp");
        supportingFactors = supportingFactors == null ? List.of() : List.copyOf(supportingFactors);
    }

    public static DifficultyProfile of(String difficultyId, Long studentId, DifficultyLevel recommendedDifficulty,
                                        DifficultyScore challengeScore, DifficultyConfidence confidence,
                                        String explanation, List<String> supportingFactors,
                                        DifficultySummary adaptationSummary) {
        return new DifficultyProfile(difficultyId, studentId, recommendedDifficulty, challengeScore, confidence,
                explanation, supportingFactors, adaptationSummary, LocalDateTime.now());
    }
}
