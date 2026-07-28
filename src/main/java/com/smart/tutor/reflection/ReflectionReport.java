package com.smart.tutor.reflection;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

public record ReflectionReport(
        String reflectionId,
        Long studentId,
        ReflectionScore reflectionScore,
        ReflectionScore decisionQuality,
        ReflectionScore recommendationEffectiveness,
        ReflectionScore difficultyEffectiveness,
        ReflectionScore learningPathEffectiveness,
        ReflectionScore goalAchievement,
        ReflectionScore learningEffectiveness,
        List<ReflectionObservation> strengths,
        List<ReflectionObservation> weaknesses,
        List<ReflectionObservation> improvementOpportunities,
        ReflectionConfidence reflectionConfidence,
        List<ReflectionInsight> insights,
        ReflectionSummary reflectionSummary,
        LocalDateTime timestamp) {

    public ReflectionReport {
        Objects.requireNonNull(reflectionId, "reflectionId");
        Objects.requireNonNull(studentId, "studentId");
        Objects.requireNonNull(reflectionScore, "reflectionScore");
        Objects.requireNonNull(decisionQuality, "decisionQuality");
        Objects.requireNonNull(recommendationEffectiveness, "recommendationEffectiveness");
        Objects.requireNonNull(difficultyEffectiveness, "difficultyEffectiveness");
        Objects.requireNonNull(learningPathEffectiveness, "learningPathEffectiveness");
        Objects.requireNonNull(goalAchievement, "goalAchievement");
        Objects.requireNonNull(learningEffectiveness, "learningEffectiveness");
        Objects.requireNonNull(reflectionConfidence, "reflectionConfidence");
        Objects.requireNonNull(reflectionSummary, "reflectionSummary");
        Objects.requireNonNull(timestamp, "timestamp");
        strengths = strengths == null ? List.of() : List.copyOf(strengths);
        weaknesses = weaknesses == null ? List.of() : List.copyOf(weaknesses);
        improvementOpportunities = improvementOpportunities == null ? List.of() : List.copyOf(improvementOpportunities);
        insights = insights == null ? List.of() : List.copyOf(insights);
    }

    public static ReflectionReport of(String reflectionId, Long studentId, ReflectionScore reflectionScore,
                                       ReflectionScore decisionQuality, ReflectionScore recommendationEffectiveness,
                                       ReflectionScore difficultyEffectiveness,
                                       ReflectionScore learningPathEffectiveness, ReflectionScore goalAchievement,
                                       ReflectionScore learningEffectiveness, List<ReflectionObservation> strengths,
                                       List<ReflectionObservation> weaknesses,
                                       List<ReflectionObservation> improvementOpportunities,
                                       ReflectionConfidence reflectionConfidence, List<ReflectionInsight> insights,
                                       ReflectionSummary reflectionSummary) {
        return new ReflectionReport(reflectionId, studentId, reflectionScore, decisionQuality,
                recommendationEffectiveness, difficultyEffectiveness, learningPathEffectiveness, goalAchievement,
                learningEffectiveness, strengths, weaknesses, improvementOpportunities, reflectionConfidence,
                insights, reflectionSummary, LocalDateTime.now());
    }
}
