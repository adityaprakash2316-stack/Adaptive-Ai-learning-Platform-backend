package com.smart.tutor.knowledgegap;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class KnowledgeGapConfidenceTest {

    @Test
    void ofClampsValueIntoZeroToOneRange() {
        assertThat(KnowledgeGapConfidence.of(-0.5).value()).isZero();
        assertThat(KnowledgeGapConfidence.of(1.5).value()).isEqualTo(1.0);
    }

    @Test
    void ofAssignsLowBandBelowPointFour() {
        assertThat(KnowledgeGapConfidence.of(0.2).band()).isEqualTo(KnowledgeGapConfidence.Band.LOW);
    }

    @Test
    void ofAssignsMediumBandBetweenPointFourAndPointSevenFive() {
        assertThat(KnowledgeGapConfidence.of(0.5).band()).isEqualTo(KnowledgeGapConfidence.Band.MEDIUM);
    }

    @Test
    void ofAssignsHighBandAtOrAbovePointSevenFive() {
        assertThat(KnowledgeGapConfidence.of(0.9).band()).isEqualTo(KnowledgeGapConfidence.Band.HIGH);
    }

    @Test
    void zeroReturnsLowBandAndZeroValue() {
        assertThat(KnowledgeGapConfidence.zero().value()).isZero();
        assertThat(KnowledgeGapConfidence.zero().band()).isEqualTo(KnowledgeGapConfidence.Band.LOW);
    }
}
