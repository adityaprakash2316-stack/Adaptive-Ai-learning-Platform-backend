package com.smart.tutor.difficulty;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class DifficultyFactoryTest {

    private final DifficultyFactory factory = new DifficultyFactory();

    private DifficultyContext context() {
        return new DifficultyContext(1L, com.smart.tutor.analytics.LearningAnalyticsScore.Band.MEDIUM, 0.5,
                com.smart.tutor.analytics.LearningAnalyticsScore.Band.MEDIUM, 0.5,
                com.smart.tutor.analytics.LearningAnalyticsScore.Band.MEDIUM, 0.5,
                com.smart.tutor.analytics.LearningAnalyticsScore.Band.MEDIUM, 0.5,
                com.smart.tutor.knowledgegap.KnowledgeGapScore.Band.MEDIUM, 0.3, 0, 0, 0, 0,
                com.smart.tutor.recommendation.RecommendationResult.Priority.MEDIUM, "MODERATE", "STEADY", 0.5,
                "BALANCED", List.of(), List.of(), List.of(), List.of(), List.of(), List.of());
    }

    private DifficultyRecommendation recommendation() {
        List<DifficultyAdjustment> adjustments = List.of(
                DifficultyAdjustment.of(DifficultyAdjustment.Source.LEARNING_PACE,
                        DifficultyAdjustment.Direction.MAINTAIN, 0.5, "pace reason"),
                DifficultyAdjustment.of(DifficultyAdjustment.Source.CHALLENGE_LEVEL,
                        DifficultyAdjustment.Direction.INCREASE, 0.7, "challenge reason"),
                DifficultyAdjustment.of(DifficultyAdjustment.Source.MASTERY_THRESHOLD,
                        DifficultyAdjustment.Direction.DECREASE, 0.3, "mastery reason"));
        return DifficultyRecommendation.of(DifficultyLevel.MODERATE, DifficultyScore.of(0.5),
                DifficultyConfidence.of(0.6), adjustments, "explanation text");
    }

    private DifficultyResult result() {
        return new DifficultyResult(recommendation());
    }

    @Test
    void buildAssemblesProfileFromContextAndResult() {
        DifficultyProfile profile = factory.build(1L, context(), result());

        assertThat(profile.difficultyId()).startsWith("difficulty-1-");
        assertThat(profile.studentId()).isEqualTo(1L);
        assertThat(profile.recommendedDifficulty()).isEqualTo(DifficultyLevel.MODERATE);
        assertThat(profile.challengeScore().value()).isEqualTo(0.5);
        assertThat(profile.confidence().value()).isEqualTo(0.6);
        assertThat(profile.explanation()).isEqualTo("explanation text");
        assertThat(profile.timestamp()).isNotNull();
    }

    @Test
    void buildDerivesSupportingFactorsFromAdjustments() {
        DifficultyProfile profile = factory.build(1L, context(), result());

        assertThat(profile.supportingFactors()).hasSize(3);
        assertThat(profile.supportingFactors()).anyMatch(factor -> factor.contains("LEARNING_PACE"));
        assertThat(profile.supportingFactors()).anyMatch(factor -> factor.contains("CHALLENGE_LEVEL"));
        assertThat(profile.supportingFactors()).anyMatch(factor -> factor.contains("MASTERY_THRESHOLD"));
    }

    @Test
    void buildDerivesSummaryHeadlineAndHighlights() {
        DifficultyProfile profile = factory.build(1L, context(), result());

        assertThat(profile.adaptationSummary().headline()).contains("student 1").contains("MODERATE");
        assertThat(profile.adaptationSummary().highlights()).contains("Recommended difficulty: MODERATE");
        assertThat(profile.adaptationSummary().highlights()).hasSizeGreaterThanOrEqualTo(4);
    }

    @Test
    void buildRejectsNullArguments() {
        DifficultyContext context = context();
        DifficultyResult result = result();

        assertThatThrownBy(() -> factory.build(null, context, result)).isInstanceOf(NullPointerException.class);
        assertThatThrownBy(() -> factory.build(1L, null, result)).isInstanceOf(NullPointerException.class);
        assertThatThrownBy(() -> factory.build(1L, context, null)).isInstanceOf(NullPointerException.class);
    }
}
