package com.smart.tutor.difficulty;

import com.smart.tutor.analytics.LearningAnalyticsScore;
import com.smart.tutor.recommendation.RecommendationResult;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class LearningPaceEvaluatorTest {

    private LearningPaceEvaluator evaluator;

    @BeforeEach
    void setUp() {
        evaluator = new LearningPaceEvaluator();
    }

    private DifficultyContext context(LearningAnalyticsScore.Band velocityBand, double velocityValue,
                                       double accuracyValue, List<DifficultyContext.InteractionSnapshot> interactions) {
        return new DifficultyContext(1L,
                LearningAnalyticsScore.Band.MEDIUM, 0.5,
                velocityBand, velocityValue,
                LearningAnalyticsScore.Band.MEDIUM, accuracyValue,
                LearningAnalyticsScore.Band.MEDIUM, 0.5,
                com.smart.tutor.knowledgegap.KnowledgeGapScore.Band.LOW, 0.2,
                0, 0, 0, 0,
                RecommendationResult.Priority.MEDIUM,
                "MODERATE", "STANDARD", 0.6,
                "VISUAL", List.of(), List.of(),
                interactions, List.of(), List.of(), List.of());
    }

    private DifficultyContext.InteractionSnapshot interaction(int attemptNumber) {
        return new DifficultyContext.InteractionSnapshot("ALGEBRA", "CORRECT", 0.8, 0.7, attemptNumber, 1000L,
                LocalDateTime.now());
    }

    @Test
    void evaluateReturnsTooFastWhenVelocityAndAccuracyAreHigh() {
        DifficultyContext context = context(LearningAnalyticsScore.Band.HIGH, 0.9, 0.9,
                List.of(interaction(1)));

        LearningPaceEvaluator.Result result = evaluator.evaluate(context);

        assertThat(result.pace()).isEqualTo(LearningPaceEvaluator.Pace.TOO_FAST);
    }

    @Test
    void evaluateReturnsTooSlowWhenVelocityAndAccuracyAreLow() {
        DifficultyContext context = context(LearningAnalyticsScore.Band.LOW, 0.1, 0.1,
                List.of(interaction(3)));

        LearningPaceEvaluator.Result result = evaluator.evaluate(context);

        assertThat(result.pace()).isEqualTo(LearningPaceEvaluator.Pace.TOO_SLOW);
    }

    @Test
    void evaluateAppliesAttemptPenaltyAboveThreshold() {
        DifficultyContext context = context(LearningAnalyticsScore.Band.HIGH, 0.9, 0.9,
                List.of(interaction(3), interaction(3)));

        LearningPaceEvaluator.Result result = evaluator.evaluate(context);

        assertThat(result.paceScore().value()).isLessThan(0.9);
    }

    @Test
    void evaluateRejectsNullContext() {
        assertThatThrownBy(() -> evaluator.evaluate(null)).isInstanceOf(NullPointerException.class);
    }
}
