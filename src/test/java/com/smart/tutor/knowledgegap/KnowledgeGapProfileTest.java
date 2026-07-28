package com.smart.tutor.knowledgegap;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class KnowledgeGapProfileTest {

    @Test
    void constructorDefaultsNullListsToEmpty() {
        KnowledgeGapProfile profile = new KnowledgeGapProfile(null, null, null, null, null, null, null,
                KnowledgeGapScore.of(0.5), KnowledgeGapConfidence.of(0.5), null);

        assertThat(profile.missingConcepts()).isEmpty();
        assertThat(profile.weakConcepts()).isEmpty();
        assertThat(profile.prerequisiteGaps()).isEmpty();
        assertThat(profile.masteryGaps()).isEmpty();
        assertThat(profile.forgottenConcepts()).isEmpty();
        assertThat(profile.revisionNeeds()).isEmpty();
        assertThat(profile.dependencyFindings()).isEmpty();
        assertThat(profile.reasons()).isEmpty();
    }

    @Test
    void constructorRejectsNullSeverity() {
        assertThatThrownBy(() -> new KnowledgeGapProfile(List.of(), List.of(), List.of(), List.of(), List.of(),
                List.of(), List.of(), null, KnowledgeGapConfidence.of(0.5), List.of()))
                .isInstanceOf(NullPointerException.class);
    }

    @Test
    void constructorRejectsNullConfidence() {
        assertThatThrownBy(() -> new KnowledgeGapProfile(List.of(), List.of(), List.of(), List.of(), List.of(),
                List.of(), List.of(), KnowledgeGapScore.of(0.5), null, List.of()))
                .isInstanceOf(NullPointerException.class);
    }

    @Test
    void constructorPreservesProvidedGapLists() {
        KnowledgeGap gap = KnowledgeGap.of(KnowledgeGap.Type.WEAK_CONCEPT, "Recursion", null,
                KnowledgeGapScore.of(0.5), KnowledgeGapConfidence.of(0.5), "reason");

        KnowledgeGapProfile profile = new KnowledgeGapProfile(List.of(), List.of(gap), List.of(), List.of(),
                List.of(), List.of(), List.of(), KnowledgeGapScore.of(0.5), KnowledgeGapConfidence.of(0.5),
                List.of());

        assertThat(profile.weakConcepts()).containsExactly(gap);
    }
}
