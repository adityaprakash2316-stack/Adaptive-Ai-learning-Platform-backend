package com.smart.tutor.recommendation;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class RecommendationConfidenceTest {

    @Test
    void ofClampsValueIntoZeroToOneRange() {
        assertThat(RecommendationConfidence.of(-0.5).value()).isZero();
        assertThat(RecommendationConfidence.of(1.5).value()).isEqualTo(1.0);
    }

    @Test
    void ofAssignsLowBandBelowPointFour() {
        assertThat(RecommendationConfidence.of(0.2).band()).isEqualTo(RecommendationConfidence.Band.LOW);
    }

    @Test
    void ofAssignsMediumBandBetweenPointFourAndPointSevenFive() {
        assertThat(RecommendationConfidence.of(0.5).band()).isEqualTo(RecommendationConfidence.Band.MEDIUM);
    }

    @Test
    void ofAssignsHighBandAtOrAbovePointSevenFive() {
        assertThat(RecommendationConfidence.of(0.9).band()).isEqualTo(RecommendationConfidence.Band.HIGH);
    }

    @Test
    void zeroReturnsLowBandAndZeroValue() {
        assertThat(RecommendationConfidence.zero().value()).isZero();
        assertThat(RecommendationConfidence.zero().band()).isEqualTo(RecommendationConfidence.Band.LOW);
    }
}
