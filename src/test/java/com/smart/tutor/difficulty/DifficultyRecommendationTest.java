package com.smart.tutor.difficulty;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class DifficultyRecommendationTest {

    @Test
    void ofCreatesRecommendationWithCopiedAdjustments() {
        DifficultyAdjustment adjustment = DifficultyAdjustment.of(DifficultyAdjustment.Source.LEARNING_PACE,
                DifficultyAdjustment.Direction.INCREASE, 0.8, "Fast pace observed.");

        DifficultyRecommendation recommendation = DifficultyRecommendation.of(DifficultyLevel.CHALLENGING,
                DifficultyScore.of(0.8), DifficultyConfidence.of(0.7), List.of(adjustment), "Explanation text.");

        assertThat(recommendation.level()).isEqualTo(DifficultyLevel.CHALLENGING);
        assertThat(recommendation.adjustments()).containsExactly(adjustment);
    }

    @Test
    void constructorRejectsNullExplanation() {
        assertThatThrownBy(() -> new DifficultyRecommendation(DifficultyLevel.EASY, DifficultyScore.zero(),
                DifficultyConfidence.zero(), List.of(), null)).isInstanceOf(NullPointerException.class);
    }

    @Test
    void constructorRejectsBlankExplanation() {
        assertThatThrownBy(() -> new DifficultyRecommendation(DifficultyLevel.EASY, DifficultyScore.zero(),
                DifficultyConfidence.zero(), List.of(), " ")).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void constructorDefaultsNullAdjustmentsToEmptyList() {
        DifficultyRecommendation recommendation = new DifficultyRecommendation(DifficultyLevel.MODERATE,
                DifficultyScore.zero(), DifficultyConfidence.zero(), null, "Explanation.");

        assertThat(recommendation.adjustments()).isEmpty();
    }
}
