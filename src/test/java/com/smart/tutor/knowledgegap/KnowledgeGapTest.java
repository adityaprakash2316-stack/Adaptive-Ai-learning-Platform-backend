package com.smart.tutor.knowledgegap;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class KnowledgeGapTest {

    @Test
    void ofBuildsGapWithAllFields() {
        KnowledgeGap gap = KnowledgeGap.of(KnowledgeGap.Type.WEAK_CONCEPT, "Recursion", 1L,
                KnowledgeGapScore.of(0.7), KnowledgeGapConfidence.of(0.7), "reason text");

        assertThat(gap.type()).isEqualTo(KnowledgeGap.Type.WEAK_CONCEPT);
        assertThat(gap.conceptName()).isEqualTo("Recursion");
        assertThat(gap.conceptId()).isEqualTo(1L);
        assertThat(gap.severity().value()).isEqualTo(0.7);
        assertThat(gap.confidence().value()).isEqualTo(0.7);
        assertThat(gap.reason()).isEqualTo("reason text");
    }

    @Test
    void constructorRejectsBlankConceptName() {
        assertThatThrownBy(() -> KnowledgeGap.of(KnowledgeGap.Type.WEAK_CONCEPT, " ", null,
                KnowledgeGapScore.zero(), KnowledgeGapConfidence.zero(), "reason"))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void constructorRejectsBlankReason() {
        assertThatThrownBy(() -> KnowledgeGap.of(KnowledgeGap.Type.WEAK_CONCEPT, "Recursion", null,
                KnowledgeGapScore.zero(), KnowledgeGapConfidence.zero(), " "))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void constructorRejectsNullType() {
        assertThatThrownBy(() -> KnowledgeGap.of(null, "Recursion", null,
                KnowledgeGapScore.zero(), KnowledgeGapConfidence.zero(), "reason"))
                .isInstanceOf(NullPointerException.class);
    }
}
