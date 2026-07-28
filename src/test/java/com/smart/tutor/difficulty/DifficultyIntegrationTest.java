package com.smart.tutor.difficulty;

import com.smart.tutor.analytics.LearningAnalyticsScore;
import com.smart.tutor.knowledgegap.KnowledgeGapScore;
import com.smart.tutor.recommendation.RecommendationResult;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class DifficultyIntegrationTest {

    private DifficultyAdaptationEngine engine;
    private DifficultyFactory factory;

    @BeforeEach
    void setUp() {
        LearningPaceEvaluator paceEvaluator = new LearningPaceEvaluator();
        ChallengeLevelEvaluator challengeLevelEvaluator = new ChallengeLevelEvaluator();
        MasteryThresholdEvaluator masteryThresholdEvaluator = new MasteryThresholdEvaluator();
        DifficultyPolicy policy = new DifficultyPolicy();

        DifficultyAdaptationAnalyzer analyzer = new DifficultyAdaptationAnalyzer(paceEvaluator,
                challengeLevelEvaluator, masteryThresholdEvaluator, policy);
        DifficultyAdaptationManager manager = new DifficultyAdaptationManager(analyzer);
        engine = new DifficultyAdaptationEngine(manager);
        factory = new DifficultyFactory();
    }

    private DifficultyContext.InteractionSnapshot interaction(int attemptNumber, double accuracy, double confidence) {
        return new DifficultyContext.InteractionSnapshot("QUIZ", "CORRECT", accuracy, confidence, attemptNumber,
                1000L, java.time.LocalDateTime.now());
    }

    private DifficultyContext strongStudentContext() {
        return new DifficultyContext(1L, LearningAnalyticsScore.Band.HIGH, 0.9, LearningAnalyticsScore.Band.HIGH,
                0.9, LearningAnalyticsScore.Band.HIGH, 0.9, LearningAnalyticsScore.Band.HIGH, 0.9,
                KnowledgeGapScore.Band.LOW, 0.05, 0, 0, 0, 0, RecommendationResult.Priority.LOW, "CHALLENGING",
                "FAST", 0.8, "DEEP_LEARNER", List.of("Loops", "Arrays"), List.of(),
                List.of(interaction(1, 0.9, 0.9), interaction(1, 0.95, 0.9)), List.of(), List.of(), List.of());
    }

    private DifficultyContext strugglingStudentContext() {
        return new DifficultyContext(2L, LearningAnalyticsScore.Band.LOW, 0.2, LearningAnalyticsScore.Band.LOW, 0.2,
                LearningAnalyticsScore.Band.LOW, 0.2, LearningAnalyticsScore.Band.LOW, 0.2,
                KnowledgeGapScore.Band.HIGH, 0.8, 3, 2, 2, 3, RecommendationResult.Priority.HIGH, "EASY", "SLOW",
                0.3, "SURFACE_LEARNER", List.of(), List.of("Recursion", "Loops"),
                List.of(interaction(4, 0.2, 0.2), interaction(3, 0.25, 0.25)), List.of(), List.of(), List.of());
    }

    @Test
    void fullPipelineRecommendsHigherDifficultyForStrongStudent() {
        DifficultyContext context = strongStudentContext();

        DifficultyResult result = engine.adapt(context);
        DifficultyProfile profile = factory.build(1L, context, result);

        assertThat(profile.difficultyId()).startsWith("difficulty-1-");
        assertThat(profile.studentId()).isEqualTo(1L);
        assertThat(profile.recommendedDifficulty().ordinal())
                .isGreaterThanOrEqualTo(DifficultyLevel.MODERATE.ordinal());
        assertThat(profile.supportingFactors()).isNotEmpty();
        assertThat(profile.adaptationSummary().headline()).contains("student 1");
    }

    @Test
    void fullPipelineRecommendsLowerDifficultyForStrugglingStudent() {
        DifficultyContext context = strugglingStudentContext();

        DifficultyResult result = engine.adapt(context);
        DifficultyProfile profile = factory.build(2L, context, result);

        assertThat(profile.studentId()).isEqualTo(2L);
        assertThat(profile.recommendedDifficulty().ordinal())
                .isLessThanOrEqualTo(DifficultyLevel.MODERATE.ordinal());
        assertThat(profile.explanation()).contains("Student 2");
    }

    @Test
    void fullPipelineProducesThreeAdjustmentsPerRecommendation() {
        DifficultyContext context = strongStudentContext();

        DifficultyResult result = engine.adapt(context);

        assertThat(result.recommendation().adjustments()).hasSize(3);
    }
}
