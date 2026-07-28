package com.smart.tutor.learningpath;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class LearningPathSummaryTest {

    @Test
    void ofHoldsProvidedValues() {
        LearningPathSummary summary = LearningPathSummary.of("headline", List.of("highlight-1"));

        assertThat(summary.headline()).isEqualTo("headline");
        assertThat(summary.highlights()).containsExactly("highlight-1");
    }

    @Test
    void constructorDefaultsNullHighlightsToEmpty() {
        LearningPathSummary summary = LearningPathSummary.of("headline", null);

        assertThat(summary.highlights()).isEmpty();
    }

    @Test
    void constructorRejectsBlankHeadline() {
        assertThatThrownBy(() -> LearningPathSummary.of(" ", List.of()))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void constructorRejectsNullHeadline() {
        assertThatThrownBy(() -> LearningPathSummary.of(null, List.of())).isInstanceOf(NullPointerException.class);
    }
}
