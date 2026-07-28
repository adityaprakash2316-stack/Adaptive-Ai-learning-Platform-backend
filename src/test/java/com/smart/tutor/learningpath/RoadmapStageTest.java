package com.smart.tutor.learningpath;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class RoadmapStageTest {

    @Test
    void ofHoldsProvidedValues() {
        LocalDate startDate = LocalDate.now();
        LocalDate endDate = LocalDate.now().plusDays(7);

        RoadmapStage stage = RoadmapStage.of(1, "SHORT_TERM", List.of("Loops"), List.of(), startDate, endDate);

        assertThat(stage.stageOrder()).isEqualTo(1);
        assertThat(stage.stageName()).isEqualTo("SHORT_TERM");
        assertThat(stage.concepts()).containsExactly("Loops");
        assertThat(stage.startDate()).isEqualTo(startDate);
        assertThat(stage.endDate()).isEqualTo(endDate);
    }

    @Test
    void constructorDefaultsNullListsToEmpty() {
        RoadmapStage stage = RoadmapStage.of(1, "SHORT_TERM", null, null, LocalDate.now(),
                LocalDate.now().plusDays(7));

        assertThat(stage.concepts()).isEmpty();
        assertThat(stage.paths()).isEmpty();
    }

    @Test
    void constructorRejectsStageOrderBelowOne() {
        assertThatThrownBy(() -> RoadmapStage.of(0, "SHORT_TERM", List.of(), List.of(), LocalDate.now(),
                LocalDate.now().plusDays(7))).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void constructorRejectsNullRequiredFields() {
        LocalDate date = LocalDate.now();

        assertThatThrownBy(() -> RoadmapStage.of(1, null, List.of(), List.of(), date, date.plusDays(7)))
                .isInstanceOf(NullPointerException.class);

        assertThatThrownBy(() -> RoadmapStage.of(1, "SHORT_TERM", List.of(), List.of(), null, date.plusDays(7)))
                .isInstanceOf(NullPointerException.class);

        assertThatThrownBy(() -> RoadmapStage.of(1, "SHORT_TERM", List.of(), List.of(), date, null))
                .isInstanceOf(NullPointerException.class);
    }
}
