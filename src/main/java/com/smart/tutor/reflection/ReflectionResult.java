package com.smart.tutor.reflection;

import java.util.List;
import java.util.Objects;

public record ReflectionResult(
        RecommendationEvaluator.Result recommendationEvaluation,
        DifficultyEvaluator.Result difficultyEvaluation,
        LearningPathEvaluator.Result learningPathEvaluation,
        GoalAchievementEvaluator.Result goalAchievementEvaluation,
        StudentProgressEvaluator.Result studentProgressEvaluation,
        LearningEffectivenessEvaluator.Result learningEffectivenessEvaluation,
        ReflectionScore decisionQuality,
        List<ReflectionInsight> insights) {

    public ReflectionResult {
        Objects.requireNonNull(recommendationEvaluation, "recommendationEvaluation");
        Objects.requireNonNull(difficultyEvaluation, "difficultyEvaluation");
        Objects.requireNonNull(learningPathEvaluation, "learningPathEvaluation");
        Objects.requireNonNull(goalAchievementEvaluation, "goalAchievementEvaluation");
        Objects.requireNonNull(studentProgressEvaluation, "studentProgressEvaluation");
        Objects.requireNonNull(learningEffectivenessEvaluation, "learningEffectivenessEvaluation");
        Objects.requireNonNull(decisionQuality, "decisionQuality");
        insights = insights == null ? List.of() : List.copyOf(insights);
    }
}
