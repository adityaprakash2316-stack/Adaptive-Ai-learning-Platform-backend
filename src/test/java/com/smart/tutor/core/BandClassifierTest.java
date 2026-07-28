package com.smart.tutor.core;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class BandClassifierTest {

    @Test
    void clamp01KeepsInRangeValuesUnchanged() {
        assertThat(BandClassifier.clamp01(0.5)).isEqualTo(0.5);
    }

    @Test
    void clamp01ClampsBelowZeroToZero() {
        assertThat(BandClassifier.clamp01(-0.3)).isEqualTo(0.0);
    }

    @Test
    void clamp01ClampsAboveOneToOne() {
        assertThat(BandClassifier.clamp01(1.7)).isEqualTo(1.0);
    }

    @Test
    void classifyReturnsLowBelowThreshold() {
        assertThat(BandClassifier.classify(0.1)).isEqualTo(Band.LOW);
        assertThat(BandClassifier.classify(0.39)).isEqualTo(Band.LOW);
    }

    @Test
    void classifyReturnsMediumBetweenThresholds() {
        assertThat(BandClassifier.classify(0.4)).isEqualTo(Band.MEDIUM);
        assertThat(BandClassifier.classify(0.74)).isEqualTo(Band.MEDIUM);
    }

    @Test
    void classifyReturnsHighAtOrAboveUpperThreshold() {
        assertThat(BandClassifier.classify(0.75)).isEqualTo(Band.HIGH);
        assertThat(BandClassifier.classify(1.0)).isEqualTo(Band.HIGH);
    }
}
