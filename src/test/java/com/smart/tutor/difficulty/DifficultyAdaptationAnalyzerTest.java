package com.smart.tutor.difficulty;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.within;
import static org.mockito.ArgumentMatchers.anyDouble;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DifficultyAdaptationAnalyzerTest {

    @Mock
    private LearningPaceEvaluator learningPaceEvaluator;

    @Mock
    private ChallengeLevelEvaluator challengeLevelEvaluator;

    @Mock
    private MasteryThresholdEvaluator masteryThresholdEvaluator;

    @Mock
    private DifficultyPolicy policy;

    private DifficultyAdaptationAnalyzer analyzer;

    @BeforeEach
    void setUp() {
        analyzer = new DifficultyAdaptationAnalyzer(learningPaceEvaluator, challengeLevelEvaluator,
                masteryThresholdEvaluator, policy);
    }

    private DifficultyContext context() {
        return new DifficultyContext(1L, com.smart.tutor.analytics.LearningAnalyticsScore.Band.MEDIUM, 0.5,
                com.smart.tutor.analytics.LearningAnalyticsScore.Band.MEDIUM, 0.5,
                com.smart.tutor.analytics.LearningAnalyticsScore.Band.MEDIUM, 0.5,
                com.smart.tutor.analytics.LearningAnalyticsScore.Band.MEDIUM, 0.5,
                com.smart.tutor.knowledgegap.KnowledgeGapScore.Band.MEDIUM, 0.3, 0, 0, 0, 0,
                com.smart.tutor.recommendation.RecommendationResult.Priority.MEDIUM, "MODERATE", "STEADY", 0.5,
                "BALANCED", List.of(), List.of(), List.of(), List.of(), List.of(), List.of());
    }

    private LearningPaceEvaluator.Result paceResult(LearningPaceEvaluator.Pace pace, double score) {
        return new LearningPaceEvaluator.Result(pace, DifficultyScore.of(score), DifficultyConfidence.of(0.6),
                "pace reason");
    }

    private ChallengeLevelEvaluator.Result challengeResult(ChallengeLevelEvaluator.Balance balance, double score) {
        return new ChallengeLevelEvaluator.Result(balance, DifficultyScore.of(score), DifficultyConfidence.of(0.6),
                "challenge reason");
    }

    private MasteryThresholdEvaluator.Result masteryResult(boolean ready, double score) {
        return new MasteryThresholdEvaluator.Result(ready, DifficultyScore.of(score), DifficultyConfidence.of(0.6),
                "mastery reason");
    }

    @Test
    void analyzeCombinesEvaluatorScoresIntoRecommendation() {
        when(learningPaceEvaluator.evaluate(context())).thenReturn(paceResult(LearningPaceEvaluator.Pace.ON_PACE, 0.5));
        when(challengeLevelEvaluator.evaluate(context()))
                .thenReturn(challengeResult(ChallengeLevelEvaluator.Balance.BALANCED, 0.5));
        when(masteryThresholdEvaluator.evaluate(context())).thenReturn(masteryResult(false, 0.5));
        when(policy.levelFor(anyDouble())).thenReturn(DifficultyLevel.MODERATE);

        DifficultyRecommendation recommendation = analyzer.analyze(context());

        assertThat(recommendation.level()).isEqualTo(DifficultyLevel.MODERATE);
        assertThat(recommendation.challengeScore().value()).isCloseTo(0.5, within(0.0001));
        assertThat(recommendation.confidence().value()).isEqualTo(0.6);
        assertThat(recommendation.adjustments()).hasSize(3);
        assertThat(recommendation.explanation()).contains("Student 1");
    }

    @Test
    void analyzeProducesIncreaseAdjustmentsWhenPaceFastChallengeCanIncreaseAndMasteryReady() {
        when(learningPaceEvaluator.evaluate(context())).thenReturn(paceResult(LearningPaceEvaluator.Pace.TOO_FAST, 0.9));
        when(challengeLevelEvaluator.evaluate(context()))
                .thenReturn(challengeResult(ChallengeLevelEvaluator.Balance.CAN_INCREASE, 0.9));
        when(masteryThresholdEvaluator.evaluate(context())).thenReturn(masteryResult(true, 0.9));
        when(policy.levelFor(anyDouble())).thenReturn(DifficultyLevel.CHALLENGING);

        DifficultyRecommendation recommendation = analyzer.analyze(context());

        assertThat(recommendation.adjustments()).allSatisfy(adjustment ->
                assertThat(adjustment.direction()).isEqualTo(DifficultyAdjustment.Direction.INCREASE));
    }

    @Test
    void analyzeProducesDecreaseAdjustmentsWhenPaceSlowChallengeShouldDecreaseAndMasteryLow() {
        when(learningPaceEvaluator.evaluate(context())).thenReturn(paceResult(LearningPaceEvaluator.Pace.TOO_SLOW, 0.1));
        when(challengeLevelEvaluator.evaluate(context()))
                .thenReturn(challengeResult(ChallengeLevelEvaluator.Balance.SHOULD_DECREASE, 0.1));
        when(masteryThresholdEvaluator.evaluate(context())).thenReturn(masteryResult(false, 0.1));
        when(policy.levelFor(anyDouble())).thenReturn(DifficultyLevel.EASY);

        DifficultyRecommendation recommendation = analyzer.analyze(context());

        assertThat(recommendation.adjustments()).allSatisfy(adjustment ->
                assertThat(adjustment.direction()).isEqualTo(DifficultyAdjustment.Direction.DECREASE));
    }

    @Test
    void analyzeRejectsNullContext() {
        assertThatThrownBy(() -> analyzer.analyze(null)).isInstanceOf(NullPointerException.class);
    }
}
