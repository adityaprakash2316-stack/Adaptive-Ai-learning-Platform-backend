package com.smart.tutor.personalization;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class PersonalizationConfidenceTest {

    @Test
    void ofClampsValueIntoZeroToOneRange() {
        assertThat(PersonalizationConfidence.of(-0.5).value()).isZero();
        assertThat(PersonalizationConfidence.of(1.5).value()).isEqualTo(1.0);
    }

    @Test
    void ofAssignsLowBandBelowPointFour() {
        assertThat(PersonalizationConfidence.of(0.2).band()).isEqualTo(PersonalizationConfidence.Band.LOW);
    }

    @Test
    void ofAssignsMediumBandBetweenPointFourAndPointSevenFive() {
        assertThat(PersonalizationConfidence.of(0.5).band()).isEqualTo(PersonalizationConfidence.Band.MEDIUM);
    }

    @Test
    void ofAssignsHighBandAtOrAbovePointSevenFive() {
        assertThat(PersonalizationConfidence.of(0.9).band()).isEqualTo(PersonalizationConfidence.Band.HIGH);
    }

    @Test
    void zeroReturnsLowBandAndZeroValue() {
        assertThat(PersonalizationConfidence.zero().value()).isZero();
        assertThat(PersonalizationConfidence.zero().band()).isEqualTo(PersonalizationConfidence.Band.LOW);
    }
}
