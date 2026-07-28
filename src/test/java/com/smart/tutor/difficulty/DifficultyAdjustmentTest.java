package com.smart.tutor.difficulty;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class DifficultyAdjustmentTest {

    @Test
    void ofCreatesAdjustmentWithClampedWeight() {
        DifficultyAdjustment adjustment = DifficultyAdjustment.of(DifficultyAdjustment.Source.LEARNING_PACE,
                DifficultyAdjustment.Direction.INCREASE, 1.5, "Pace is too fast.");

        assertThat(adjustment.weight()).isEqualTo(1.0);
        assertThat(adjustment.source()).isEqualTo(DifficultyAdjustment.Source.LEARNING_PACE);
        assertThat(adjustment.direction()).isEqualTo(DifficultyAdjustment.Direction.INCREASE);
    }

    @Test
    void constructorRejectsBlankReason() {
        assertThatThrownBy(() -> DifficultyAdjustment.of(DifficultyAdjustment.Source.CHALLENGE_LEVEL,
                DifficultyAdjustment.Direction.MAINTAIN, 0.5, " "))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void constructorRejectsNullSource() {
        assertThatThrownBy(() -> new DifficultyAdjustment(null, DifficultyAdjustment.Direction.MAINTAIN, 0.5,
                "reason")).isInstanceOf(NullPointerException.class);
    }

    @Test
    void constructorRejectsNullDirection() {
        assertThatThrownBy(() -> new DifficultyAdjustment(DifficultyAdjustment.Source.MASTERY_THRESHOLD, null, 0.5,
                "reason")).isInstanceOf(NullPointerException.class);
    }
}
