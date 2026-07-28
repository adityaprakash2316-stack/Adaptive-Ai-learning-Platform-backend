package com.smart.tutor.analytics;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class LearningAnalyticsScoreTest {

    @Test
    void ofClampsValuesAboveOneAndBelowZero() {
        assertThat(LearningAnalyticsScore.of(1.5).value()).isEqualTo(1.0);
        assertThat(LearningAnalyticsScore.of(-0.5).value()).isEqualTo(0.0);
    }

    @Test
    void bandBoundariesAreCorrectlyAssigned() {
        assertThat(LearningAnalyticsScore.of(0.0).band()).isEqualTo(LearningAnalyticsScore.Band.LOW);
        assertThat(LearningAnalyticsScore.of(0.39).band()).isEqualTo(LearningAnalyticsScore.Band.LOW);
        assertThat(LearningAnalyticsScore.of(0.4).band()).isEqualTo(LearningAnalyticsScore.Band.MEDIUM);
        assertThat(LearningAnalyticsScore.of(0.74).band()).isEqualTo(LearningAnalyticsScore.Band.MEDIUM);
        assertThat(LearningAnalyticsScore.of(0.75).band()).isEqualTo(LearningAnalyticsScore.Band.HIGH);
        assertThat(LearningAnalyticsScore.of(1.0).band()).isEqualTo(LearningAnalyticsScore.Band.HIGH);
    }

    @Test
    void zeroFactoryReturnsLowBandZeroScore() {
        LearningAnalyticsScore score = LearningAnalyticsScore.zero();

        assertThat(score.value()).isZero();
        assertThat(score.band()).isEqualTo(LearningAnalyticsScore.Band.LOW);
    }

    @Test
    void canonicalConstructorClampsWithoutRecomputingBand() {
        LearningAnalyticsScore score = new LearningAnalyticsScore(2.0, LearningAnalyticsScore.Band.LOW);

        assertThat(score.value()).isEqualTo(1.0);
        assertThat(score.band()).isEqualTo(LearningAnalyticsScore.Band.LOW);
    }
}
