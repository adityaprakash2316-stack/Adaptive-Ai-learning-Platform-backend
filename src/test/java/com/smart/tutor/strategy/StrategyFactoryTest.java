package com.smart.tutor.strategy;

import com.smart.tutor.diagnosis.LearningDiagnosisProfile;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Strategy Factory tests (Chapter 9D).
 *
 * Verifies {@link StrategyFactory#build} assembles confidence, summary,
 * and explanation correctly around a given {@link StrategyContext}/
 * {@link StrategyRanking} pair -- mirrors {@code
 * LearningDiagnosisFactoryTest}'s own shape.
 */
class StrategyFactoryTest {

    private final StrategyFactory factory = new StrategyFactory();

    private StrategyContext contextWith(double diagnosisConfidenceOverall, boolean reliable) {
        return new StrategyContext("diagnosis-fac-1", 2L, 3L, "reasoning-1",
                LearningDiagnosisProfile.LearningStyle.VISUAL,
                LearningDiagnosisProfile.KnowledgeReadinessLevel.MEDIUM,
                LearningDiagnosisProfile.LearningFoundation.MODERATE,
                LearningDiagnosisProfile.RetentionStatus.AVERAGE,
                LearningDiagnosisProfile.ReasoningAbility.AVERAGE,
                LearningDiagnosisProfile.ConfidenceLevel.MEDIUM,
                LearningDiagnosisProfile.MotivationLevel.MEDIUM,
                LearningDiagnosisProfile.LearningMomentumLevel.STABLE,
                LearningDiagnosisProfile.LearningStabilityLevel.MODERATE,
                LearningDiagnosisProfile.CognitiveLoadLevel.MEDIUM,
                diagnosisConfidenceOverall, reliable, 0.7, LocalDateTime.now());
    }

    private StrategyEvaluation evaluation(StrategyType type, double overall) {
        return new StrategyEvaluation(type, new StrategyScore(overall, overall, 0.5, 0.5), type + " rationale");
    }

    @Test
    void buildProducesStrategyIdAndCopiesContextFields() {
        StrategyContext context = contextWith(0.8, true);
        StrategyRanking ranking = new StrategyRanking(List.of(
                evaluation(StrategyType.VISUAL_LEARNING, 0.9),
                evaluation(StrategyType.CODE_FIRST, 0.5)));

        StrategyResult result = factory.build(context, ranking);

        assertNotNull(result.strategyId());
        assertEquals(2L, result.studentId());
        assertEquals(3L, result.sessionId());
        assertEquals("diagnosis-fac-1", result.diagnosisId());
        assertEquals(StrategyType.VISUAL_LEARNING, result.selectedStrategy());
        assertEquals(0.9, result.rankingScore(), 1e-9);
        assertEquals("VISUAL_LEARNING rationale", result.selectionReason());
        assertEquals(List.of(StrategyType.CODE_FIRST), result.alternativeStrategies());
        assertSame(ranking, result.ranking());
    }

    @Test
    void buildFlagsUnreliableDiagnosisAsWarningFinding() {
        StrategyContext context = contextWith(0.2, false);
        StrategyRanking ranking = new StrategyRanking(List.of(evaluation(StrategyType.VISUAL_LEARNING, 0.9)));

        StrategyResult result = factory.build(context, ranking);

        assertTrue(result.explanation().findings().stream()
                .anyMatch(f -> f.code().equals("STRATEGY_UNRELIABLE_DIAGNOSIS")));
    }

    @Test
    void buildFlagsSingleCandidateAsInfoFinding() {
        StrategyContext context = contextWith(0.8, true);
        StrategyRanking ranking = new StrategyRanking(List.of(evaluation(StrategyType.VISUAL_LEARNING, 0.9)));

        StrategyResult result = factory.build(context, ranking);

        assertTrue(result.explanation().findings().stream()
                .anyMatch(f -> f.code().equals("STRATEGY_SINGLE_CANDIDATE")));
    }

    @Test
    void buildFlagsCloseRankingAsWarningWhenMarginBelowThreshold() {
        StrategyContext context = contextWith(0.8, true);
        StrategyRanking ranking = new StrategyRanking(List.of(
                evaluation(StrategyType.VISUAL_LEARNING, 0.90),
                evaluation(StrategyType.CODE_FIRST, 0.89)));

        StrategyResult result = factory.build(context, ranking);

        assertTrue(result.explanation().findings().stream()
                .anyMatch(f -> f.code().equals("STRATEGY_CLOSE_RANKING")));
    }

    @Test
    void buildDoesNotFlagCloseRankingWhenMarginIsWide() {
        StrategyContext context = contextWith(0.8, true);
        StrategyRanking ranking = new StrategyRanking(List.of(
                evaluation(StrategyType.VISUAL_LEARNING, 0.9),
                evaluation(StrategyType.CODE_FIRST, 0.3)));

        StrategyResult result = factory.build(context, ranking);

        assertTrue(result.explanation().findings().stream()
                .noneMatch(f -> f.code().equals("STRATEGY_CLOSE_RANKING")));
    }

    @Test
    void buildFlagsLowOverallConfidenceAsWarning() {
        // diagnosisReliability=0.2, rankingMargin small -> overall well below 0.6 threshold
        StrategyContext context = contextWith(0.2, false);
        StrategyRanking ranking = new StrategyRanking(List.of(
                evaluation(StrategyType.VISUAL_LEARNING, 0.5),
                evaluation(StrategyType.CODE_FIRST, 0.49)));

        StrategyResult result = factory.build(context, ranking);

        assertFalse(result.confidence().isReliable());
        assertTrue(result.explanation().findings().stream()
                .anyMatch(f -> f.code().equals("STRATEGY_LOW_CONFIDENCE")));
    }

    @Test
    void buildAlwaysIncludesStrategySelectedFinding() {
        StrategyContext context = contextWith(0.8, true);
        StrategyRanking ranking = new StrategyRanking(List.of(evaluation(StrategyType.REVISION, 0.7)));

        StrategyResult result = factory.build(context, ranking);

        assertTrue(result.explanation().findings().stream()
                .anyMatch(f -> f.code().equals("STRATEGY_SELECTED")));
    }

    @Test
    void buildProducesDistinctStrategyIdsAcrossCalls() {
        StrategyContext context = contextWith(0.8, true);
        StrategyRanking ranking = new StrategyRanking(List.of(evaluation(StrategyType.REVISION, 0.7)));

        StrategyResult first = factory.build(context, ranking);
        StrategyResult second = factory.build(context, ranking);

        assertNotEquals(first.strategyId(), second.strategyId());
    }

    @Test
    void buildTeacherSummaryHeadlineMentionsStudentIdAndAlternatives() {
        StrategyContext context = contextWith(0.8, true);
        StrategyRanking ranking = new StrategyRanking(List.of(
                evaluation(StrategyType.VISUAL_LEARNING, 0.9),
                evaluation(StrategyType.CODE_FIRST, 0.5)));

        StrategyResult result = factory.build(context, ranking);

        assertTrue(result.teacherSummary().headline().contains("Student 2"));
        assertFalse(result.teacherSummary().highlights().isEmpty());
        assertTrue(result.teacherSummary().highlights().stream()
                .anyMatch(h -> h.contains("Alternative")));
    }

    @Test
    void buildConfidenceOverallStaysWithinZeroToOneBounds() {
        StrategyContext context = contextWith(1.0, true);
        StrategyRanking ranking = new StrategyRanking(List.of(
                evaluation(StrategyType.VISUAL_LEARNING, 1.0),
                evaluation(StrategyType.CODE_FIRST, 0.0)));

        StrategyResult result = factory.build(context, ranking);

        assertTrue(result.confidence().overall() >= 0.0 && result.confidence().overall() <= 1.0);
        assertTrue(result.confidence().diagnosisReliability() >= 0.0 && result.confidence().diagnosisReliability() <= 1.0);
        assertTrue(result.confidence().rankingMargin() >= 0.0 && result.confidence().rankingMargin() <= 1.0);
    }
}
