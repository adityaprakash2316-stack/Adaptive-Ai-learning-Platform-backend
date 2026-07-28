package com.smart.tutor.knowledgegap;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class KnowledgeGapHistoryTest {

    @Test
    void settersAndGettersRoundTrip() {
        KnowledgeGapHistory history = new KnowledgeGapHistory();
        LocalDateTime now = LocalDateTime.now();

        history.setId(1L);
        history.setGapId("gap-1");
        history.setStudentId(2L);
        history.setSeverityValue(0.6);
        history.setSeverityBand("MEDIUM");
        history.setConfidenceValue(0.7);
        history.setConfidenceBand("HIGH");
        history.setMissingConceptCount(1);
        history.setWeakConceptCount(2);
        history.setPrerequisiteGapCount(3);
        history.setMasteryGapCount(4);
        history.setForgottenConceptCount(5);
        history.setRevisionNeedCount(6);
        history.setHeadline("headline");
        history.setGeneratedAt(now);
        history.setCreatedAt(now);

        assertThat(history.getId()).isEqualTo(1L);
        assertThat(history.getGapId()).isEqualTo("gap-1");
        assertThat(history.getStudentId()).isEqualTo(2L);
        assertThat(history.getSeverityValue()).isEqualTo(0.6);
        assertThat(history.getSeverityBand()).isEqualTo("MEDIUM");
        assertThat(history.getConfidenceValue()).isEqualTo(0.7);
        assertThat(history.getConfidenceBand()).isEqualTo("HIGH");
        assertThat(history.getMissingConceptCount()).isEqualTo(1);
        assertThat(history.getWeakConceptCount()).isEqualTo(2);
        assertThat(history.getPrerequisiteGapCount()).isEqualTo(3);
        assertThat(history.getMasteryGapCount()).isEqualTo(4);
        assertThat(history.getForgottenConceptCount()).isEqualTo(5);
        assertThat(history.getRevisionNeedCount()).isEqualTo(6);
        assertThat(history.getHeadline()).isEqualTo("headline");
        assertThat(history.getGeneratedAt()).isEqualTo(now);
        assertThat(history.getCreatedAt()).isEqualTo(now);
    }

    @Test
    void highlightsRoundTripThroughDelimitedStorage() {
        KnowledgeGapHistory history = new KnowledgeGapHistory();

        history.setHighlights(List.of("A", "B", "C"));

        assertThat(history.getHighlights()).containsExactly("A", "B", "C");
    }

    @Test
    void highlightsReturnsEmptyListWhenNeverSet() {
        KnowledgeGapHistory history = new KnowledgeGapHistory();

        assertThat(history.getHighlights()).isEmpty();
    }

    @Test
    void revisionAreasRoundTripThroughDelimitedStorage() {
        KnowledgeGapHistory history = new KnowledgeGapHistory();

        history.setRevisionAreas(List.of("Recursion", "Loops"));

        assertThat(history.getRevisionAreas()).containsExactly("Recursion", "Loops");
    }

    @Test
    void revisionAreasReturnsEmptyListWhenSetToEmpty() {
        KnowledgeGapHistory history = new KnowledgeGapHistory();

        history.setRevisionAreas(List.of());

        assertThat(history.getRevisionAreas()).isEmpty();
    }

    @Test
    void onCreateSetsCreatedAtWhenAbsent() throws Exception {
        KnowledgeGapHistory history = new KnowledgeGapHistory();

        var method = KnowledgeGapHistory.class.getDeclaredMethod("onCreate");
        method.setAccessible(true);
        method.invoke(history);

        assertThat(history.getCreatedAt()).isNotNull();
    }
}
