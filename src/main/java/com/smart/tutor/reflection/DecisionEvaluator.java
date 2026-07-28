package com.smart.tutor.reflection;

import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Component
public class DecisionEvaluator {

    private final RecommendationEvaluator recommendationEvaluator;
    private final DifficultyEvaluator difficultyEvaluator;
    private final LearningPathEvaluator learningPathEvaluator;
    private final GoalAchievementEvaluator goalAchievementEvaluator;
    private final StudentProgressEvaluator studentProgressEvaluator;
    private final LearningEffectivenessEvaluator learningEffectivenessEvaluator;

    public DecisionEvaluator(RecommendationEvaluator recommendationEvaluator,
                              DifficultyEvaluator difficultyEvaluator,
                              LearningPathEvaluator learningPathEvaluator,
                              GoalAchievementEvaluator goalAchievementEvaluator,
                              StudentProgressEvaluator studentProgressEvaluator,
                              LearningEffectivenessEvaluator learningEffectivenessEvaluator) {
        this.recommendationEvaluator = recommendationEvaluator;
        this.difficultyEvaluator = difficultyEvaluator;
        this.learningPathEvaluator = learningPathEvaluator;
        this.goalAchievementEvaluator = goalAchievementEvaluator;
        this.studentProgressEvaluator = studentProgressEvaluator;
        this.learningEffectivenessEvaluator = learningEffectivenessEvaluator;
    }

    public ReflectionResult evaluate(ReflectionContext context) {
        Objects.requireNonNull(context, "context");

        RecommendationEvaluator.Result recommendationEvaluation = recommendationEvaluator.evaluate(context);
        DifficultyEvaluator.Result difficultyEvaluation = difficultyEvaluator.evaluate(context);
        LearningPathEvaluator.Result learningPathEvaluation = learningPathEvaluator.evaluate(context);
        GoalAchievementEvaluator.Result goalAchievementEvaluation = goalAchievementEvaluator.evaluate(context);
        StudentProgressEvaluator.Result studentProgressEvaluation = studentProgressEvaluator.evaluate(context);
        LearningEffectivenessEvaluator.Result learningEffectivenessEvaluation =
                learningEffectivenessEvaluator.evaluate(context);

        double decisionQualityValue = List.of(
                        recommendationEvaluation.effectiveness().value(),
                        difficultyEvaluation.matchScore().value(),
                        learningPathEvaluation.pathEffectiveness().value(),
                        goalAchievementEvaluation.achievementScore().value(),
                        studentProgressEvaluation.progressScore().value(),
                        learningEffectivenessEvaluation.effectivenessScore().value())
                .stream().mapToDouble(Double::doubleValue).average().orElse(0.0);
        ReflectionScore decisionQuality = ReflectionScore.of(decisionQualityValue);

        List<ReflectionInsight> insights = buildInsights(recommendationEvaluation, difficultyEvaluation,
                learningPathEvaluation, goalAchievementEvaluation, studentProgressEvaluation,
                learningEffectivenessEvaluation);

        return new ReflectionResult(recommendationEvaluation, difficultyEvaluation, learningPathEvaluation,
                goalAchievementEvaluation, studentProgressEvaluation, learningEffectivenessEvaluation,
                decisionQuality, insights);
    }

    private List<ReflectionInsight> buildInsights(RecommendationEvaluator.Result recommendationEvaluation,
                                                    DifficultyEvaluator.Result difficultyEvaluation,
                                                    LearningPathEvaluator.Result learningPathEvaluation,
                                                    GoalAchievementEvaluator.Result goalAchievementEvaluation,
                                                    StudentProgressEvaluator.Result studentProgressEvaluation,
                                                    LearningEffectivenessEvaluator.Result learningEffectivenessEvaluation) {
        List<ReflectionInsight> insights = new ArrayList<>();

        insights.add(ReflectionInsight.of(ReflectionInsight.Type.RECOMMENDATION_EFFECTIVENESS,
                recommendationEvaluation.notes(), "recommendation"));
        insights.add(ReflectionInsight.of(ReflectionInsight.Type.DIFFICULTY_EFFECTIVENESS,
                difficultyEvaluation.notes(), "difficulty"));
        insights.add(ReflectionInsight.of(ReflectionInsight.Type.LEARNING_PATH_EFFECTIVENESS,
                learningPathEvaluation.notes(), "learningPath"));
        insights.add(ReflectionInsight.of(ReflectionInsight.Type.GOAL_ACHIEVEMENT,
                goalAchievementEvaluation.notes(), "goals"));
        insights.add(ReflectionInsight.of(ReflectionInsight.Type.ENGAGEMENT_GROWTH,
                studentProgressEvaluation.notes(), "studentProgress"));
        insights.add(ReflectionInsight.of(ReflectionInsight.Type.SESSION_CONSISTENCY,
                "Session consistency measured at " + String.format("%.3f", studentProgressEvaluation.sessionConsistency()) + ".",
                "studentProgress"));
        insights.add(ReflectionInsight.of(ReflectionInsight.Type.LEARNING_VELOCITY_IMPROVEMENT,
                "Learning velocity improvement signal measured at "
                        + String.format("%.3f", studentProgressEvaluation.learningVelocityImprovement()) + ".",
                "studentProgress"));
        insights.add(ReflectionInsight.of(ReflectionInsight.Type.RETENTION,
                "Retention measured at " + String.format("%.3f", learningEffectivenessEvaluation.retention()) + ".",
                "learningEffectiveness"));
        insights.add(ReflectionInsight.of(ReflectionInsight.Type.KNOWLEDGE_GROWTH,
                "Knowledge growth signal measured at "
                        + String.format("%.3f", learningEffectivenessEvaluation.knowledgeGrowth()) + ".",
                "learningEffectiveness"));
        insights.add(ReflectionInsight.of(ReflectionInsight.Type.CONFIDENCE_GROWTH,
                "Confidence growth signal measured at "
                        + String.format("%.3f", learningEffectivenessEvaluation.confidenceGrowth()) + ".",
                "learningEffectiveness"));
        insights.add(ReflectionInsight.of(ReflectionInsight.Type.LEARNING_IMPROVEMENT,
                learningEffectivenessEvaluation.notes(), "learningEffectiveness"));

        return insights;
    }
}
