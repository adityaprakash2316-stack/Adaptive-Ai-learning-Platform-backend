package com.smart.tutor.difficulty;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class DifficultyResultTest {

    @Test
    void constructorAcceptsValidRecommendation() {
        DifficultyRecommendation recommendation = DifficultyRecommendation.of(DifficultyLevel.MODERATE,
                DifficultyScore.of(0.5), DifficultyConfidence.of(0.5), List.of(), "Explanation.");

        DifficultyResult result = new DifficultyResult(recommendation);

        assertThat(result.recommendation()).isSameAs(recommendation);
    }

    @Test
    void constructorRejectsNullRecommendation() {
        assertThatThrownBy(() -> new DifficultyResult(null)).isInstanceOf(NullPointerException.class);
    }
}
