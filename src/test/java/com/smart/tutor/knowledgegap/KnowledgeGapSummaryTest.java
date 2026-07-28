package com.smart.tutor.knowledgegap;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class KnowledgeGapSummaryTest {

    @Test
    void ofBuildsSummaryWithHeadlineAndHighlights() {
        KnowledgeGapSummary summary = KnowledgeGapSummary.of("Headline", List.of("Highlight"));

        assertThat(summary.headline()).isEqualTo("Headline");
        assertThat(summary.highlights()).containsExactly("Highlight");
    }

    @Test
    void constructorRejectsBlankHeadline() {
        assertThatThrownBy(() -> KnowledgeGapSummary.of(" ", List.of()))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void constructorDefaultsNullHighlightsToEmptyList() {
        KnowledgeGapSummary summary = KnowledgeGapSummary.of("Headline", null);

        assertThat(summary.highlights()).isEmpty();
    }
}
