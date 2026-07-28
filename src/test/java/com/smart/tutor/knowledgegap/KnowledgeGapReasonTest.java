package com.smart.tutor.knowledgegap;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class KnowledgeGapReasonTest {

    @Test
    void ofBuildsReasonWithAllFields() {
        KnowledgeGapReason reason = KnowledgeGapReason.of(KnowledgeGapCategory.WEAK, "WEAK_CONCEPT", "description");

        assertThat(reason.category()).isEqualTo(KnowledgeGapCategory.WEAK);
        assertThat(reason.code()).isEqualTo("WEAK_CONCEPT");
        assertThat(reason.description()).isEqualTo("description");
    }

    @Test
    void constructorRejectsBlankDescription() {
        assertThatThrownBy(() -> KnowledgeGapReason.of(KnowledgeGapCategory.WEAK, "WEAK_CONCEPT", " "))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void constructorRejectsNullCategory() {
        assertThatThrownBy(() -> KnowledgeGapReason.of(null, "WEAK_CONCEPT", "description"))
                .isInstanceOf(NullPointerException.class);
    }
}
