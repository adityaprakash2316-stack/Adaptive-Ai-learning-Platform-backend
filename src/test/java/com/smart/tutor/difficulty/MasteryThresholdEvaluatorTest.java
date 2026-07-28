package com.smart.tutor.difficulty;

import com.smart.tutor.analytics.LearningAnalyticsScore;
import com.smart.tutor.knowledgegap.KnowledgeGapScore;
import com.smart.tutor.recommendation.RecommendationResult;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class MasteryThresholdEvaluatorTest {

    private MasteryThresholdEvaluator evaluator;

    @BeforeEach
    void setUp() {
        evaluator = new MasteryThresholdEvaluator();
    }

    private DifficultyContext context(double masteryValue, int masteryGapCount, int forgottenConceptCount,
                                       int prerequisiteGapCount, List<String> strongConcepts,
                                       List<String> weakConcepts) {
        return new DifficultyContext(1L,
                LearningAnalyticsScore.Band.MEDIUM, masteryValue,
                LearningAnalyticsScore.Band.MEDIUM, 0.5,
                LearningAnalyticsScore.Band.MEDIUM, 0.5,
                LearningAnalyticsScore.Band.MEDIUM, 0.5,
                KnowledgeGapScore.Band.LOW, 0.2,
                masteryGapCount, forgottenConceptCount, 0, prerequisiteGapCount,
                RecommendationResult.Priority.MEDIUM,
                "MODERATE", "STANDARD", 0.6,
                "VISUAL", strongConcepts, weakConcepts,
                List.of(), List.of(), List.of(), List.of());
    }

    @Test
    void evaluateMarksReadyForAdvancementWhenMasteryIsHighAndNoPrerequisiteGaps() {
        DifficultyContext context = context(0.9, 0, 0, 0, List.of("Algebra"), List.of());

        MasteryThresholdEvaluator.Result result = evaluator.evaluate(context);

        assertThat(result.readyForAdvancement()).isTrue();
    }

    @Test
    void evaluateMarksNotReadyWhenPrerequisiteGapsExist() {
        DifficultyContext context = context(0.9, 0, 0, 2, List.of("Algebra"), List.of());

        MasteryThresholdEvaluator.Result result = evaluator.evaluate(context);

        assertThat(result.readyForAdvancement()).isFalse();
    }

    @Test
    void evaluatePenalizesReadinessForEachOutstandingGap() {
        DifficultyContext contextWithoutGaps = context(0.9, 0, 0, 0, List.of(), List.of());
        DifficultyContext contextWithGaps = context(0.9, 2, 1, 0, List.of(), List.of());

        MasteryThresholdEvaluator.Result withoutGaps = evaluator.evaluate(contextWithoutGaps);
        MasteryThresholdEvaluator.Result withGaps = evaluator.evaluate(contextWithGaps);

        assertThat(withGaps.readinessScore().value()).isLessThan(withoutGaps.readinessScore().value());
    }

    @Test
    void evaluateRejectsNullContext() {
        assertThatThrownBy(() -> evaluator.evaluate(null)).isInstanceOf(NullPointerException.class);
    }
}
