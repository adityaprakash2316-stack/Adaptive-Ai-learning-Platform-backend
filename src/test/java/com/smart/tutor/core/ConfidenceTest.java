package com.smart.tutor.core;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class ConfidenceTest {

    @Test
    void ofClampsAndBandsTheValue() {
        Confidence confidence = Confidence.of(0.6);

        assertThat(confidence.value()).isEqualTo(0.6);
        assertThat(confidence.band()).isEqualTo(Band.MEDIUM);
    }

    @Test
    void zeroReturnsLowBandZeroValue() {
        Confidence confidence = Confidence.zero();

        assertThat(confidence.value()).isZero();
        assertThat(confidence.band()).isEqualTo(Band.LOW);
    }
}
