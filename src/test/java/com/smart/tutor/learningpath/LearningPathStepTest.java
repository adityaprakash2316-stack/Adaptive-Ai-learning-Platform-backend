package com.smart.tutor.learningpath;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class LearningPathStepTest {

    @Test
    void ofHoldsProvidedValues() {
        LearningPathStep step = LearningPathStep.of(1, "Loops", true, "MASTERED");

        assertThat(step.stepOrder()).isEqualTo(1);
        assertThat(step.conceptName()).isEqualTo("Loops");
        assertThat(step.prerequisiteSatisfied()).isTrue();
        assertThat(step.stepStatus()).isEqualTo("MASTERED");
    }

    @Test
    void constructorRejectsBlankConceptName() {
        assertThatThrownBy(() -> LearningPathStep.of(1, " ", true, "PENDING"))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void constructorRejectsStepOrderBelowOne() {
        assertThatThrownBy(() -> LearningPathStep.of(0, "Loops", true, "PENDING"))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void constructorRejectsNullConceptNameOrStatus() {
        assertThatThrownBy(() -> LearningPathStep.of(1, null, true, "PENDING"))
                .isInstanceOf(NullPointerException.class);

        assertThatThrownBy(() -> LearningPathStep.of(1, "Loops", true, null))
                .isInstanceOf(NullPointerException.class);
    }
}
