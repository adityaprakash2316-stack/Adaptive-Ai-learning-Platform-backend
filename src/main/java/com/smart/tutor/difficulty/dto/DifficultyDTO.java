package com.smart.tutor.difficulty.dto;

import com.smart.tutor.difficulty.DifficultyConfidence;
import com.smart.tutor.difficulty.DifficultyLevel;
import com.smart.tutor.difficulty.DifficultyScore;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

public record DifficultyDTO(
        String difficultyId,
        Long studentId,
        DifficultyLevel recommendedDifficulty,
        double challengeScoreValue,
        DifficultyScore.Band challengeScoreBand,
        double confidenceValue,
        DifficultyConfidence.Band confidenceBand,
        String explanation,
        List<String> supportingFactors,
        String headline,
        List<String> highlights,
        LocalDateTime timestamp) {

    public DifficultyDTO {
        Objects.requireNonNull(difficultyId, "difficultyId");
        Objects.requireNonNull(studentId, "studentId");
        Objects.requireNonNull(recommendedDifficulty, "recommendedDifficulty");
        Objects.requireNonNull(challengeScoreBand, "challengeScoreBand");
        Objects.requireNonNull(confidenceBand, "confidenceBand");
        Objects.requireNonNull(explanation, "explanation");
        Objects.requireNonNull(headline, "headline");
        Objects.requireNonNull(timestamp, "timestamp");
        supportingFactors = supportingFactors == null ? List.of() : List.copyOf(supportingFactors);
        highlights = highlights == null ? List.of() : List.copyOf(highlights);
    }
}
