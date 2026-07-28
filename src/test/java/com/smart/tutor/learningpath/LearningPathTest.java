package com.smart.tutor.learningpath;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class LearningPathTest {

    @Test
    void ofHoldsProvidedValues() {
        LearningPathStep step = LearningPathStep.of(1, "Loops", true, "MASTERED");
        LocalDate completionDate = LocalDate.now().plusDays(7);

        LearningPath path = LearningPath.of("path-1", "goal-1", List.of(step), completionDate);

        assertThat(path.pathId()).isEqualTo("path-1");
        assertThat(path.goalId()).isEqualTo("goal-1");
        assertThat(path.steps()).containsExactly(step);
        assertThat(path.estimatedCompletionDate()).isEqualTo(completionDate);
    }

    @Test
    void constructorDefaultsNullStepsToEmpty() {
        LearningPath path = LearningPath.of("path-2", "goal-2", null, LocalDate.now().plusDays(7));

        assertThat(path.steps()).isEmpty();
    }

    @Test
    void constructorRejectsNullRequiredFields() {
        LocalDate date = LocalDate.now().plusDays(7);

        assertThatThrownBy(() -> LearningPath.of(null, "goal-3", List.of(), date))
                .isInstanceOf(NullPointerException.class);

        assertThatThrownBy(() -> LearningPath.of("path-3", null, List.of(), date))
                .isInstanceOf(NullPointerException.class);

        assertThatThrownBy(() -> LearningPath.of("path-4", "goal-4", List.of(), null))
                .isInstanceOf(NullPointerException.class);
    }
}
