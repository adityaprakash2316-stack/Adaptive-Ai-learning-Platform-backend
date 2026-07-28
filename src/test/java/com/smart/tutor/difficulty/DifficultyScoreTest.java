package com.smart.tutor.difficulty;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class DifficultyScoreTest {

    @Test
    void ofClampsValueIntoZeroToOneRange() {
        assertThat(DifficultyScore.of(-0.5).value()).isZero();
        assertThat(DifficultyScore.of(1.5).value()).isEqualTo(1.0);
    }

    @Test
    void ofAssignsLowBandBelowPointFour() {
        assertThat(DifficultyScore.of(0.2).band()).isEqualTo(DifficultyScore.Band.LOW);
    }

    @Test
    void ofAssignsMediumBandBetweenPointFourAndPointSevenFive() {
        assertThat(DifficultyScore.of(0.5).band()).isEqualTo(DifficultyScore.Band.MEDIUM);
    }

    @Test
    void ofAssignsHighBandAtOrAbovePointSevenFive() {
        assertThat(DifficultyScore.of(0.9).band()).isEqualTo(DifficultyScore.Band.HIGH);
    }

    @Test
    void zeroReturnsLowBandAndZeroValue() {
        assertThat(DifficultyScore.zero().value()).isZero();
        assertThat(DifficultyScore.zero().band()).isEqualTo(DifficultyScore.Band.LOW);
    }
}
