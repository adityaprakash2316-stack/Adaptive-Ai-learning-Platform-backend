package com.smart.tutor.learningpath;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class GoalRecommendationTest {

    private LearningRoadmap roadmap() {
        return LearningRoadmap.of("roadmap-1", 1L, List.of(), RoadmapSummary.of("headline", List.of()));
    }

    @Test
    void ofHoldsProvidedValues() {
        LocalDate completionDate = LocalDate.now().plusDays(7);
        LearningRoadmap roadmap = roadmap();

        GoalRecommendation recommendation = GoalRecommendation.of(List.of(), roadmap, List.of(), List.of(),
                List.of("goal-1"), completionDate, "explanation");

        assertThat(recommendation.roadmap()).isSameAs(roadmap);
        assertThat(recommendation.priorityOrder()).containsExactly("goal-1");
        assertThat(recommendation.expectedCompletionDate()).isEqualTo(completionDate);
        assertThat(recommendation.explanation()).isEqualTo("explanation");
    }

    @Test
    void constructorDefaultsNullListsToEmpty() {
        GoalRecommendation recommendation = GoalRecommendation.of(null, roadmap(), null, null, null,
                LocalDate.now().plusDays(7), "explanation");

        assertThat(recommendation.goals()).isEmpty();
        assertThat(recommendation.milestones()).isEmpty();
        assertThat(recommendation.progressTargets()).isEmpty();
        assertThat(recommendation.priorityOrder()).isEmpty();
    }

    @Test
    void constructorRejectsNullRequiredFields() {
        assertThatThrownBy(() -> GoalRecommendation.of(List.of(), null, List.of(), List.of(), List.of(),
                LocalDate.now().plusDays(7), "explanation")).isInstanceOf(NullPointerException.class);

        assertThatThrownBy(() -> GoalRecommendation.of(List.of(), roadmap(), List.of(), List.of(), List.of(), null,
                "explanation")).isInstanceOf(NullPointerException.class);

        assertThatThrownBy(() -> GoalRecommendation.of(List.of(), roadmap(), List.of(), List.of(), List.of(),
                LocalDate.now().plusDays(7), null)).isInstanceOf(NullPointerException.class);
    }
}
