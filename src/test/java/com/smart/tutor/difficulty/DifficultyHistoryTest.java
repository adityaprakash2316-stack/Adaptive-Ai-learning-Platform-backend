package com.smart.tutor.difficulty;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class DifficultyHistoryTest {

    @Test
    void settersAndGettersRoundTrip() {
        DifficultyHistory history = new DifficultyHistory();
        LocalDateTime now = LocalDateTime.now();

        history.setId(1L);
        history.setDifficultyId("difficulty-1");
        history.setStudentId(2L);
        history.setRecommendedDifficulty("MODERATE");
        history.setChallengeScoreValue(0.5);
        history.setChallengeScoreBand("MEDIUM");
        history.setConfidenceValue(0.6);
        history.setConfidenceBand("MEDIUM");
        history.setExplanation("explanation");
        history.setSupportingFactorsSummary("factor-1;;factor-2");
        history.setHighlightsSummary("highlight-1;;highlight-2");
        history.setGeneratedAt(now);
        history.setCreatedAt(now);

        assertThat(history.getId()).isEqualTo(1L);
        assertThat(history.getDifficultyId()).isEqualTo("difficulty-1");
        assertThat(history.getStudentId()).isEqualTo(2L);
        assertThat(history.getRecommendedDifficulty()).isEqualTo("MODERATE");
        assertThat(history.getChallengeScoreValue()).isEqualTo(0.5);
        assertThat(history.getChallengeScoreBand()).isEqualTo("MEDIUM");
        assertThat(history.getConfidenceValue()).isEqualTo(0.6);
        assertThat(history.getConfidenceBand()).isEqualTo("MEDIUM");
        assertThat(history.getExplanation()).isEqualTo("explanation");
        assertThat(history.getSupportingFactorsSummary()).isEqualTo("factor-1;;factor-2");
        assertThat(history.getHighlightsSummary()).isEqualTo("highlight-1;;highlight-2");
        assertThat(history.getGeneratedAt()).isEqualTo(now);
        assertThat(history.getCreatedAt()).isEqualTo(now);
    }

    @Test
    void supportingFactorsRoundTripThroughDelimitedStorage() {
        DifficultyHistory history = new DifficultyHistory();

        history.setSupportingFactors(List.of("A", "B", "C"));

        assertThat(history.getSupportingFactors()).containsExactly("A", "B", "C");
    }

    @Test
    void supportingFactorsReturnsEmptyListWhenNeverSet() {
        DifficultyHistory history = new DifficultyHistory();

        assertThat(history.getSupportingFactors()).isEmpty();
    }

    @Test
    void highlightsRoundTripThroughDelimitedStorage() {
        DifficultyHistory history = new DifficultyHistory();

        history.setHighlights(List.of("X", "Y"));

        assertThat(history.getHighlights()).containsExactly("X", "Y");
    }

    @Test
    void highlightsReturnsEmptyListWhenSetToEmpty() {
        DifficultyHistory history = new DifficultyHistory();

        history.setHighlights(List.of());

        assertThat(history.getHighlights()).isEmpty();
    }

    @Test
    void onCreateSetsCreatedAtWhenAbsent() throws Exception {
        DifficultyHistory history = new DifficultyHistory();
        assertThat(history.getCreatedAt()).isNull();

        var method = DifficultyHistory.class.getDeclaredMethod("onCreate");
        method.setAccessible(true);
        method.invoke(history);

        assertThat(history.getCreatedAt()).isNotNull();
    }
}
