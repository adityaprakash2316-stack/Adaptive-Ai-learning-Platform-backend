package com.smart.tutor.reflection;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class DecisionEvaluatorTest {

    private final DecisionEvaluator decisionEvaluator = new DecisionEvaluator(
            new RecommendationEvaluator(), new DifficultyEvaluator(), new LearningPathEvaluator(),
            new GoalAchievementEvaluator(), new StudentProgressEvaluator(), new LearningEffectivenessEvaluator());

    @Test
    void evaluateAggregatesAllSubEvaluatorResultsIntoReflectionResult() {
        ReflectionContext context = ReflectionTestFixtures.context(1L);

        ReflectionResult result = decisionEvaluator.evaluate(context);

        assertThat(result.recommendationEvaluation()).isNotNull();
        assertThat(result.difficultyEvaluation()).isNotNull();
        assertThat(result.learningPathEvaluation()).isNotNull();
        assertThat(result.goalAchievementEvaluation()).isNotNull();
        assertThat(result.studentProgressEvaluation()).isNotNull();
        assertThat(result.learningEffectivenessEvaluation()).isNotNull();
        assertThat(result.decisionQuality()).isNotNull();
        assertThat(result.insights()).isNotEmpty();
    }

    @Test
    void decisionQualityIsAverageOfSubScores() {
        ReflectionContext context = ReflectionTestFixtures.context(1L);

        ReflectionResult result = decisionEvaluator.evaluate(context);

        double expected = (result.recommendationEvaluation().effectiveness().value()
                + result.difficultyEvaluation().matchScore().value()
                + result.learningPathEvaluation().pathEffectiveness().value()
                + result.goalAchievementEvaluation().achievementScore().value()
                + result.studentProgressEvaluation().progressScore().value()
                + result.learningEffectivenessEvaluation().effectivenessScore().value()) / 6.0;

        assertThat(result.decisionQuality().value()).isCloseTo(expected, org.assertj.core.api.Assertions.within(0.001));
    }

    @Test
    void evaluateRejectsNullContext() {
        assertThatThrownBy(() -> decisionEvaluator.evaluate(null)).isInstanceOf(NullPointerException.class);
    }
}
