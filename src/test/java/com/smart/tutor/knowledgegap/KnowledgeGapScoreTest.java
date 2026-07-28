package com.smart.tutor.knowledgegap;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class KnowledgeGapScoreTest {

    @Test
    void ofClampsValueIntoZeroToOneRange() {
        assertThat(KnowledgeGapScore.of(-0.5).value()).isZero();
        assertThat(KnowledgeGapScore.of(1.5).value()).isEqualTo(1.0);
    }

    @Test
    void ofAssignsLowBandBelowPointFour() {
        assertThat(KnowledgeGapScore.of(0.2).band()).isEqualTo(KnowledgeGapScore.Band.LOW);
    }

    @Test
    void ofAssignsMediumBandBetweenPointFourAndPointSevenFive() {
        assertThat(KnowledgeGapScore.of(0.5).band()).isEqualTo(KnowledgeGapScore.Band.MEDIUM);
    }

    @Test
    void ofAssignsHighBandAtOrAbovePointSevenFive() {
        assertThat(KnowledgeGapScore.of(0.9).band()).isEqualTo(KnowledgeGapScore.Band.HIGH);
    }

    @Test
    void zeroReturnsLowBandAndZeroValue() {
        assertThat(KnowledgeGapScore.zero().value()).isZero();
        assertThat(KnowledgeGapScore.zero().band()).isEqualTo(KnowledgeGapScore.Band.LOW);
    }
}
