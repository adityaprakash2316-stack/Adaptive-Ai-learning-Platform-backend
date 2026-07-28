package com.smart.tutor.difficulty;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class DifficultyPolicyTest {

    private DifficultyPolicy policy;

    @BeforeEach
    void setUp() {
        policy = new DifficultyPolicy();
    }

    @Test
    void levelForReturnsVeryEasyBelowPointOneFive() {
        assertThat(policy.levelFor(0.1)).isEqualTo(DifficultyLevel.VERY_EASY);
    }

    @Test
    void levelForReturnsEasyBelowPointThreeFive() {
        assertThat(policy.levelFor(0.3)).isEqualTo(DifficultyLevel.EASY);
    }

    @Test
    void levelForReturnsModerateBelowPointFiveFive() {
        assertThat(policy.levelFor(0.5)).isEqualTo(DifficultyLevel.MODERATE);
    }

    @Test
    void levelForReturnsModeratelyChallengingBelowPointSeven() {
        assertThat(policy.levelFor(0.65)).isEqualTo(DifficultyLevel.MODERATELY_CHALLENGING);
    }

    @Test
    void levelForReturnsChallengingBelowPointEightFive() {
        assertThat(policy.levelFor(0.8)).isEqualTo(DifficultyLevel.CHALLENGING);
    }

    @Test
    void levelForReturnsAdvancedAtOrAbovePointEightFive() {
        assertThat(policy.levelFor(0.9)).isEqualTo(DifficultyLevel.ADVANCED);
    }

    @Test
    void stepUpMovesToNextLevel() {
        assertThat(policy.stepUp(DifficultyLevel.EASY)).isEqualTo(DifficultyLevel.MODERATE);
    }

    @Test
    void stepUpDoesNotExceedAdvanced() {
        assertThat(policy.stepUp(DifficultyLevel.ADVANCED)).isEqualTo(DifficultyLevel.ADVANCED);
    }

    @Test
    void stepDownMovesToPreviousLevel() {
        assertThat(policy.stepDown(DifficultyLevel.MODERATE)).isEqualTo(DifficultyLevel.EASY);
    }

    @Test
    void stepDownDoesNotGoBelowVeryEasy() {
        assertThat(policy.stepDown(DifficultyLevel.VERY_EASY)).isEqualTo(DifficultyLevel.VERY_EASY);
    }
}
