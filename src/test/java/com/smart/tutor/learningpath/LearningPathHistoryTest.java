package com.smart.tutor.learningpath;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class LearningPathHistoryTest {

    @Test
    void priorityOrderRoundTripsThroughDelimitedString() {
        LearningPathHistory history = new LearningPathHistory();

        history.setPriorityOrder(List.of("goal-1", "goal-2"));

        assertThat(history.getPriorityOrderSummary()).isEqualTo("goal-1;;goal-2");
        assertThat(history.getPriorityOrder()).containsExactly("goal-1", "goal-2");
    }

    @Test
    void priorityOrderIsEmptyWhenNullOrEmpty() {
        LearningPathHistory history = new LearningPathHistory();

        history.setPriorityOrder(null);
        assertThat(history.getPriorityOrder()).isEmpty();

        history.setPriorityOrder(List.of());
        assertThat(history.getPriorityOrder()).isEmpty();
    }

    @Test
    void highlightsRoundTripThroughDelimitedString() {
        LearningPathHistory history = new LearningPathHistory();

        history.setHighlights(List.of("highlight-1", "highlight-2"));

        assertThat(history.getHighlightsSummary()).isEqualTo("highlight-1;;highlight-2");
        assertThat(history.getHighlights()).containsExactly("highlight-1", "highlight-2");
    }

    @Test
    void highlightsAreEmptyWhenNullOrEmpty() {
        LearningPathHistory history = new LearningPathHistory();

        history.setHighlights(null);
        assertThat(history.getHighlights()).isEmpty();

        history.setHighlights(List.of());
        assertThat(history.getHighlights()).isEmpty();
    }

    @Test
    void onCreateSetsCreatedAtWhenNull() {
        LearningPathHistory history = new LearningPathHistory();

        assertThat(history.getCreatedAt()).isNull();

        history.onCreate();

        assertThat(history.getCreatedAt()).isNotNull();
    }

    @Test
    void onCreateDoesNotOverrideExistingCreatedAt() {
        LearningPathHistory history = new LearningPathHistory();
        LocalDateTime fixed = LocalDateTime.of(2024, 1, 1, 0, 0);
        history.setCreatedAt(fixed);

        history.onCreate();

        assertThat(history.getCreatedAt()).isEqualTo(fixed);
    }

    @Test
    void gettersAndSettersRoundTrip() {
        LearningPathHistory history = new LearningPathHistory();
        history.setId(1L);
        history.setLearningPathId("learning-path-1");
        history.setStudentId(2L);
        history.setPrimaryGoalType("SHORT_TERM");
        history.setGoalCount(3);
        history.setMilestoneCount(5);
        history.setExpectedCompletionTimeline(LocalDate.now());
        history.setHeadline("headline text");
        LocalDateTime generatedAt = LocalDateTime.now();
        history.setGeneratedAt(generatedAt);

        assertThat(history.getId()).isEqualTo(1L);
        assertThat(history.getLearningPathId()).isEqualTo("learning-path-1");
        assertThat(history.getStudentId()).isEqualTo(2L);
        assertThat(history.getPrimaryGoalType()).isEqualTo("SHORT_TERM");
        assertThat(history.getGoalCount()).isEqualTo(3);
        assertThat(history.getMilestoneCount()).isEqualTo(5);
        assertThat(history.getHeadline()).isEqualTo("headline text");
        assertThat(history.getGeneratedAt()).isEqualTo(generatedAt);
    }
}
