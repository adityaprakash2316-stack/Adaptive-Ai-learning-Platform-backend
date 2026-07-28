package com.smart.tutor.learningpath;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class RoadmapSummaryTest {

    @Test
    void ofHoldsProvidedValues() {
        RoadmapSummary summary = RoadmapSummary.of("headline", List.of("highlight-1"));

        assertThat(summary.headline()).isEqualTo("headline");
        assertThat(summary.highlights()).containsExactly("highlight-1");
    }

    @Test
    void constructorDefaultsNullHighlightsToEmpty() {
        RoadmapSummary summary = RoadmapSummary.of("headline", null);

        assertThat(summary.highlights()).isEmpty();
    }

    @Test
    void constructorRejectsBlankHeadline() {
        assertThatThrownBy(() -> RoadmapSummary.of(" ", List.of())).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void constructorRejectsNullHeadline() {
        assertThatThrownBy(() -> RoadmapSummary.of(null, List.of())).isInstanceOf(NullPointerException.class);
    }
}
