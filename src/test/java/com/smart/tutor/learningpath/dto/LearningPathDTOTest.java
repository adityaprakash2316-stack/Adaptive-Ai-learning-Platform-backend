package com.smart.tutor.learningpath.dto;

import com.smart.tutor.learningpath.LearningRoadmap;
import com.smart.tutor.learningpath.RoadmapSummary;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class LearningPathDTOTest {

    private LearningRoadmap roadmap() {
        return LearningRoadmap.of("roadmap-1", 1L, List.of(), RoadmapSummary.of("headline", List.of()));
    }

    @Test
    void constructorRejectsNullRequiredFields() {
        LearningRoadmap roadmap = roadmap();
        LocalDate targetDate = LocalDate.now().plusDays(7);
        LocalDateTime timestamp = LocalDateTime.now();

        assertThatThrownBy(() -> new LearningPathDTO(null, 1L, List.of(), roadmap, List.of(), List.of(), List.of(),
                targetDate, "headline", List.of(), timestamp)).isInstanceOf(NullPointerException.class);

        assertThatThrownBy(() -> new LearningPathDTO("learning-path-1", null, List.of(), roadmap, List.of(),
                List.of(), List.of(), targetDate, "headline", List.of(), timestamp))
                .isInstanceOf(NullPointerException.class);

        assertThatThrownBy(() -> new LearningPathDTO("learning-path-1", 1L, List.of(), null, List.of(), List.of(),
                List.of(), targetDate, "headline", List.of(), timestamp)).isInstanceOf(NullPointerException.class);

        assertThatThrownBy(() -> new LearningPathDTO("learning-path-1", 1L, List.of(), roadmap, List.of(), List.of(),
                List.of(), null, "headline", List.of(), timestamp)).isInstanceOf(NullPointerException.class);

        assertThatThrownBy(() -> new LearningPathDTO("learning-path-1", 1L, List.of(), roadmap, List.of(), List.of(),
                List.of(), targetDate, null, List.of(), timestamp)).isInstanceOf(NullPointerException.class);

        assertThatThrownBy(() -> new LearningPathDTO("learning-path-1", 1L, List.of(), roadmap, List.of(), List.of(),
                List.of(), targetDate, "headline", List.of(), null)).isInstanceOf(NullPointerException.class);
    }

    @Test
    void constructorDefaultsNullListsToEmpty() {
        LearningPathDTO dto = new LearningPathDTO("learning-path-1", 1L, null, roadmap(), null, null, null,
                LocalDate.now().plusDays(7), "headline", null, LocalDateTime.now());

        assertThat(dto.learningGoals()).isEmpty();
        assertThat(dto.milestones()).isEmpty();
        assertThat(dto.progressTargets()).isEmpty();
        assertThat(dto.priorityOrder()).isEmpty();
        assertThat(dto.highlights()).isEmpty();
    }

    @Test
    void constructorStoresProvidedValues() {
        LocalDate targetDate = LocalDate.now().plusDays(7);
        LocalDateTime timestamp = LocalDateTime.now();
        LearningRoadmap roadmap = roadmap();

        LearningPathDTO dto = new LearningPathDTO("learning-path-1", 1L, List.of(), roadmap, List.of(), List.of(),
                List.of("goal-1"), targetDate, "headline", List.of("highlight-1"), timestamp);

        assertThat(dto.learningPathId()).isEqualTo("learning-path-1");
        assertThat(dto.studentId()).isEqualTo(1L);
        assertThat(dto.learningRoadmap()).isEqualTo(roadmap);
        assertThat(dto.priorityOrder()).containsExactly("goal-1");
        assertThat(dto.expectedCompletionTimeline()).isEqualTo(targetDate);
        assertThat(dto.headline()).isEqualTo("headline");
        assertThat(dto.highlights()).containsExactly("highlight-1");
        assertThat(dto.timestamp()).isEqualTo(timestamp);
    }
}
