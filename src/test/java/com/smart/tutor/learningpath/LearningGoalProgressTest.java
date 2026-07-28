package com.smart.tutor.learningpath;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class LearningGoalProgressTest {

    @Test
    void ofHoldsProvidedValues() {
        LearningGoalProgress progress = LearningGoalProgress.of("goal-1", 100.0, 60.0, LearningGoalStatus.IN_PROGRESS);

        assertThat(progress.goalId()).isEqualTo("goal-1");
        assertThat(progress.targetPercentComplete()).isEqualTo(100.0);
        assertThat(progress.currentPercentComplete()).isEqualTo(60.0);
        assertThat(progress.status()).isEqualTo(LearningGoalStatus.IN_PROGRESS);
    }

    @Test
    void constructorClampsPercentagesToValidRange() {
        LearningGoalProgress progress = LearningGoalProgress.of("goal-2", 150.0, -20.0, LearningGoalStatus.AT_RISK);

        assertThat(progress.targetPercentComplete()).isEqualTo(100.0);
        assertThat(progress.currentPercentComplete()).isEqualTo(0.0);
    }

    @Test
    void constructorRejectsNullGoalId() {
        assertThatThrownBy(() -> LearningGoalProgress.of(null, 100.0, 50.0, LearningGoalStatus.IN_PROGRESS))
                .isInstanceOf(NullPointerException.class);
    }

    @Test
    void constructorRejectsNullStatus() {
        assertThatThrownBy(() -> LearningGoalProgress.of("goal-3", 100.0, 50.0, null))
                .isInstanceOf(NullPointerException.class);
    }
}
