package com.smart.tutor.reflection.dto;

import com.smart.tutor.reflection.ReflectionConfidence;
import com.smart.tutor.reflection.ReflectionInsight;
import com.smart.tutor.reflection.ReflectionObservation;
import com.smart.tutor.reflection.ReflectionScore;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

public record ReflectionDTO(
        String reflectionId,
        Long studentId,
        double reflectionScoreValue,
        ReflectionScore.Band reflectionScoreBand,
        double decisionQualityValue,
        double recommendationEffectivenessValue,
        double difficultyEffectivenessValue,
        double learningPathEffectivenessValue,
        double goalAchievementValue,
        double learningEffectivenessValue,
        List<ReflectionObservation> strengths,
        List<ReflectionObservation> weaknesses,
        List<ReflectionObservation> improvementOpportunities,
        double confidenceValue,
        ReflectionConfidence.Band confidenceBand,
        List<ReflectionInsight> insights,
        String headline,
        List<String> highlights,
        LocalDateTime timestamp) {

    public ReflectionDTO {
        Objects.requireNonNull(reflectionId, "reflectionId");
        Objects.requireNonNull(studentId, "studentId");
        Objects.requireNonNull(reflectionScoreBand, "reflectionScoreBand");
        Objects.requireNonNull(confidenceBand, "confidenceBand");
        Objects.requireNonNull(headline, "headline");
        Objects.requireNonNull(timestamp, "timestamp");
        strengths = strengths == null ? List.of() : List.copyOf(strengths);
        weaknesses = weaknesses == null ? List.of() : List.copyOf(weaknesses);
        improvementOpportunities = improvementOpportunities == null ? List.of() : List.copyOf(improvementOpportunities);
        insights = insights == null ? List.of() : List.copyOf(insights);
        highlights = highlights == null ? List.of() : List.copyOf(highlights);
    }
}
