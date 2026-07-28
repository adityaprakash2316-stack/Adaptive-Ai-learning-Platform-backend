package com.smart.tutor.difficulty;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class DifficultyConfidenceTest {

    @Test
    void ofClampsValueIntoZeroToOneRange() {
        assertThat(DifficultyConfidence.of(-0.5).value()).isZero();
        assertThat(DifficultyConfidence.of(1.5).value()).isEqualTo(1.0);
    }

    @Test
    void ofAssignsLowBandBelowPointFour() {
        assertThat(DifficultyConfidence.of(0.2).band()).isEqualTo(DifficultyConfidence.Band.LOW);
    }

    @Test
    void ofAssignsMediumBandBetweenPointFourAndPointSevenFive() {
        assertThat(DifficultyConfidence.of(0.5).band()).isEqualTo(DifficultyConfidence.Band.MEDIUM);
    }

    @Test
    void ofAssignsHighBandAtOrAbovePointSevenFive() {
        assertThat(DifficultyConfidence.of(0.9).band()).isEqualTo(DifficultyConfidence.Band.HIGH);
    }

    @Test
    void zeroReturnsLowBandAndZeroValue() {
        assertThat(DifficultyConfidence.zero().value()).isZero();
        assertThat(DifficultyConfidence.zero().band()).isEqualTo(DifficultyConfidence.Band.LOW);
    }
}
