package com.smart.tutor.difficulty;

import com.smart.tutor.analytics.LearningAnalyticsScore;
import com.smart.tutor.knowledgegap.KnowledgeGapScore;
import com.smart.tutor.recommendation.RecommendationResult;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ChallengeLevelEvaluatorTest {

    private ChallengeLevelEvaluator evaluator;

    @BeforeEach
    void setUp() {
        evaluator = new ChallengeLevelEvaluator();
    }

    private DifficultyContext context(double engagementValue, KnowledgeGapScore.Band gapBand, double gapValue,
                                       List<DifficultyContext.InteractionSnapshot> interactions) {
        return new DifficultyContext(1L,
                LearningAnalyticsScore.Band.MEDIUM, 0.5,
                LearningAnalyticsScore.Band.MEDIUM, 0.5,
                LearningAnalyticsScore.Band.MEDIUM, 0.5,
                LearningAnalyticsScore.Band.MEDIUM, engagementValue,
                gapBand, gapValue,
                0, 0, 0, 0,
                RecommendationResult.Priority.MEDIUM,
                "MODERATE", "STANDARD", 0.6,
                "VISUAL", List.of(), List.of(),
                interactions, List.of(), List.of(), List.of());
    }

    private DifficultyContext.InteractionSnapshot interaction(double confidenceScore) {
        return new DifficultyContext.InteractionSnapshot("ALGEBRA", "CORRECT", 0.8, confidenceScore, 1, 1000L,
                LocalDateTime.now());
    }

    @Test
    void evaluateReturnsCanIncreaseWhenConfidenceAndEngagementAreHighAndGapIsLow() {
        DifficultyContext context = context(0.9, KnowledgeGapScore.Band.LOW, 0.05, List.of(interaction(0.9)));

        ChallengeLevelEvaluator.Result result = evaluator.evaluate(context);

        assertThat(result.balance()).isEqualTo(ChallengeLevelEvaluator.Balance.CAN_INCREASE);
    }

    @Test
    void evaluateReturnsShouldDecreaseWhenConfidenceIsLowAndGapIsHigh() {
        DifficultyContext context = context(0.1, KnowledgeGapScore.Band.HIGH, 0.9, List.of(interaction(0.1)));

        ChallengeLevelEvaluator.Result result = evaluator.evaluate(context);

        assertThat(result.balance()).isEqualTo(ChallengeLevelEvaluator.Balance.SHOULD_DECREASE);
    }

    @Test
    void evaluateDefaultsConfidenceWhenNoInteractionsPresent() {
        DifficultyContext context = context(0.5, KnowledgeGapScore.Band.MEDIUM, 0.5, List.of());

        ChallengeLevelEvaluator.Result result = evaluator.evaluate(context);

        assertThat(result.balance()).isEqualTo(ChallengeLevelEvaluator.Balance.BALANCED);
    }

    @Test
    void evaluateRejectsNullContext() {
        assertThatThrownBy(() -> evaluator.evaluate(null)).isInstanceOf(NullPointerException.class);
    }
}
