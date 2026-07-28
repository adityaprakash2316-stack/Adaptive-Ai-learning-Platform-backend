package com.smart.tutor.learningpath;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class LearningRoadmapTest {

    @Test
    void ofHoldsProvidedValues() {
        RoadmapSummary summary = RoadmapSummary.of("headline", List.of());

        LearningRoadmap roadmap = LearningRoadmap.of("roadmap-1", 1L, List.of(), summary);

        assertThat(roadmap.roadmapId()).isEqualTo("roadmap-1");
        assertThat(roadmap.studentId()).isEqualTo(1L);
        assertThat(roadmap.stages()).isEmpty();
        assertThat(roadmap.summary()).isSameAs(summary);
    }

    @Test
    void constructorDefaultsNullStagesToEmpty() {
        RoadmapSummary summary = RoadmapSummary.of("headline", List.of());

        LearningRoadmap roadmap = LearningRoadmap.of("roadmap-2", 1L, null, summary);

        assertThat(roadmap.stages()).isEmpty();
    }

    @Test
    void constructorRejectsNullRequiredFields() {
        RoadmapSummary summary = RoadmapSummary.of("headline", List.of());

        assertThatThrownBy(() -> LearningRoadmap.of(null, 1L, List.of(), summary))
                .isInstanceOf(NullPointerException.class);

        assertThatThrownBy(() -> LearningRoadmap.of("roadmap-3", null, List.of(), summary))
                .isInstanceOf(NullPointerException.class);

        assertThatThrownBy(() -> LearningRoadmap.of("roadmap-4", 1L, List.of(), null))
                .isInstanceOf(NullPointerException.class);
    }
}
