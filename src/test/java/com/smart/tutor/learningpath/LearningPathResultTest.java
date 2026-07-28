package com.smart.tutor.learningpath;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class LearningPathResultTest {

    private LearningRoadmap roadmap() {
        return LearningRoadmap.of("roadmap-1", 1L, List.of(), RoadmapSummary.of("headline", List.of()));
    }

    private LearningPathSummary summary() {
        return LearningPathSummary.of("headline", List.of("highlight-1"));
    }

    @Test
    void ofGeneratesTimestamp() {
        LearningPathResult result = LearningPathResult.of("learning-path-1", 1L, List.of(), roadmap(), List.of(),
                List.of(), List.of(), LocalDate.now().plusDays(7), summary());

        assertThat(result.learningPathId()).isEqualTo("learning-path-1");
        assertThat(result.studentId()).isEqualTo(1L);
        assertThat(result.timestamp()).isNotNull();
    }

    @Test
    void constructorDefaultsNullListsToEmpty() {
        LearningPathResult result = LearningPathResult.of("learning-path-2", 1L, null, roadmap(), null, null, null,
                LocalDate.now().plusDays(7), summary());

        assertThat(result.learningGoals()).isEmpty();
        assertThat(result.milestones()).isEmpty();
        assertThat(result.progressTargets()).isEmpty();
        assertThat(result.priorityOrder()).isEmpty();
    }

    @Test
    void constructorRejectsNullRequiredFields() {
        LocalDate date = LocalDate.now().plusDays(7);

        assertThatThrownBy(() -> LearningPathResult.of(null, 1L, List.of(), roadmap(), List.of(), List.of(),
                List.of(), date, summary())).isInstanceOf(NullPointerException.class);

        assertThatThrownBy(() -> LearningPathResult.of("learning-path-3", null, List.of(), roadmap(), List.of(),
                List.of(), List.of(), date, summary())).isInstanceOf(NullPointerException.class);

        assertThatThrownBy(() -> LearningPathResult.of("learning-path-4", 1L, List.of(), null, List.of(), List.of(),
                List.of(), date, summary())).isInstanceOf(NullPointerException.class);

        assertThatThrownBy(() -> LearningPathResult.of("learning-path-5", 1L, List.of(), roadmap(), List.of(),
                List.of(), List.of(), null, summary())).isInstanceOf(NullPointerException.class);

        assertThatThrownBy(() -> LearningPathResult.of("learning-path-6", 1L, List.of(), roadmap(), List.of(),
                List.of(), List.of(), date, null)).isInstanceOf(NullPointerException.class);
    }
}
