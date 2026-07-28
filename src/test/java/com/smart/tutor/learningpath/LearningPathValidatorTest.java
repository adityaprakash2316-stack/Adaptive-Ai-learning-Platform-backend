package com.smart.tutor.learningpath;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class LearningPathValidatorTest {

    private final LearningPathValidator validator = new LearningPathValidator();

    @Test
    void validateNormalizesOutOfOrderSteps() {
        LearningPathStep stepThree = LearningPathStep.of(3, "Recursion", true, "PENDING");
        LearningPathStep stepOne = LearningPathStep.of(1, "Loops", true, "MASTERED");
        LearningPathStep stepTwo = LearningPathStep.of(2, "Arrays", true, "PENDING");
        LearningPath path = LearningPath.of("path-1", "goal-1", List.of(stepThree, stepOne, stepTwo),
                LocalDate.now().plusDays(10));

        LearningPath validated = validator.validate(path);

        assertThat(validated.steps()).extracting(LearningPathStep::conceptName)
                .containsExactly("Loops", "Arrays", "Recursion");
        assertThat(validated.steps()).extracting(LearningPathStep::stepOrder).containsExactly(1, 2, 3);
    }

    @Test
    void validateReturnsPathUnchangedWhenNoSteps() {
        LearningPath path = LearningPath.of("path-2", "goal-2", List.of(), LocalDate.now().plusDays(5));

        LearningPath validated = validator.validate(path);

        assertThat(validated).isSameAs(path);
    }

    @Test
    void validateAllValidatesEveryPath() {
        LearningPathStep stepTwo = LearningPathStep.of(2, "Arrays", true, "PENDING");
        LearningPathStep stepOne = LearningPathStep.of(1, "Loops", true, "MASTERED");
        LearningPath path = LearningPath.of("path-3", "goal-3", List.of(stepTwo, stepOne),
                LocalDate.now().plusDays(10));

        List<LearningPath> validated = validator.validateAll(List.of(path));

        assertThat(validated.get(0).steps()).extracting(LearningPathStep::conceptName)
                .containsExactly("Loops", "Arrays");
    }

    @Test
    void validateRejectsNullPath() {
        assertThatThrownBy(() -> validator.validate(null)).isInstanceOf(NullPointerException.class);
    }

    @Test
    void validateAllRejectsNullList() {
        assertThatThrownBy(() -> validator.validateAll(null)).isInstanceOf(NullPointerException.class);
    }
}
