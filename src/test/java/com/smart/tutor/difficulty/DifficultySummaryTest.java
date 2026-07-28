package com.smart.tutor.difficulty;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class DifficultySummaryTest {

    @Test
    void ofCreatesSummaryWithHighlights() {
        DifficultySummary summary = DifficultySummary.of("Headline text.", List.of("Highlight one"));

        assertThat(summary.headline()).isEqualTo("Headline text.");
        assertThat(summary.highlights()).containsExactly("Highlight one");
    }

    @Test
    void constructorRejectsBlankHeadline() {
        assertThatThrownBy(() -> new DifficultySummary(" ", List.of())).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void constructorDefaultsNullHighlightsToEmptyList() {
        DifficultySummary summary = new DifficultySummary("Headline.", null);

        assertThat(summary.highlights()).isEmpty();
    }
}
