package com.smart.tutor.recommendation;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class RecommendationScoreTest {

    @Test
    void ofClampsValueIntoZeroToOneRange() {
        assertThat(RecommendationScore.of(-0.5).value()).isZero();
        assertThat(RecommendationScore.of(1.5).value()).isEqualTo(1.0);
    }

    @Test
    void ofAssignsLowBandBelowPointFour() {
        assertThat(RecommendationScore.of(0.2).band()).isEqualTo(RecommendationScore.Band.LOW);
    }

    @Test
    void ofAssignsMediumBandBetweenPointFourAndPointSevenFive() {
        assertThat(RecommendationScore.of(0.5).band()).isEqualTo(RecommendationScore.Band.MEDIUM);
    }

    @Test
    void ofAssignsHighBandAtOrAbovePointSevenFive() {
        assertThat(RecommendationScore.of(0.9).band()).isEqualTo(RecommendationScore.Band.HIGH);
    }

    @Test
    void zeroReturnsLowBandAndZeroValue() {
        assertThat(RecommendationScore.zero().value()).isZero();
        assertThat(RecommendationScore.zero().band()).isEqualTo(RecommendationScore.Band.LOW);
    }
}
