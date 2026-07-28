package com.smart.tutor.core;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class ScoreTest {

    @Test
    void ofClampsAndBandsTheValue() {
        Score score = Score.of(1.5);

        assertThat(score.value()).isEqualTo(1.0);
        assertThat(score.band()).isEqualTo(Band.HIGH);
    }

    @Test
    void zeroReturnsLowBandZeroValue() {
        Score score = Score.zero();

        assertThat(score.value()).isZero();
        assertThat(score.band()).isEqualTo(Band.LOW);
    }

    @Test
    void canonicalConstructorClampsDirectlyConstructedValues() {
        Score score = new Score(-5.0, Band.LOW);

        assertThat(score.value()).isZero();
    }
}
