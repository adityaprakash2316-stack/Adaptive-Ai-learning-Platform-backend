package com.smart.tutor.learningpath;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class LearningGoalTest {

    @Test
    void ofCreatesGoalWithGeneratedTimestamp() {
        LearningGoal goal = LearningGoal.of("goal-1", 1L, LearningGoalType.WEEKLY, "Title", "description",
                List.of("Loops"), LearningGoalPriority.HIGH, LearningGoalStatus.NOT_STARTED,
                LocalDate.now().plusDays(7));

        assertThat(goal.goalId()).isEqualTo("goal-1");
        assertThat(goal.studentId()).isEqualTo(1L);
        assertThat(goal.type()).isEqualTo(LearningGoalType.WEEKLY);
        assertThat(goal.targetConcepts()).containsExactly("Loops");
        assertThat(goal.createdAt()).isNotNull();
    }

    @Test
    void constructorDefaultsNullTargetConceptsToEmpty() {
        LearningGoal goal = LearningGoal.of("goal-2", 1L, LearningGoalType.MONTHLY, "Title", "description", null,
                LearningGoalPriority.LOW, LearningGoalStatus.NOT_STARTED, LocalDate.now().plusDays(30));

        assertThat(goal.targetConcepts()).isEmpty();
    }

    @Test
    void constructorRejectsBlankTitle() {
        assertThatThrownBy(() -> LearningGoal.of("goal-3", 1L, LearningGoalType.SHORT_TERM, " ", "description",
                List.of(), LearningGoalPriority.MEDIUM, LearningGoalStatus.NOT_STARTED, LocalDate.now().plusDays(7)))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void constructorRejectsNullRequiredFields() {
        assertThatThrownBy(() -> LearningGoal.of(null, 1L, LearningGoalType.SHORT_TERM, "Title", "description",
                List.of(), LearningGoalPriority.MEDIUM, LearningGoalStatus.NOT_STARTED, LocalDate.now().plusDays(7)))
                .isInstanceOf(NullPointerException.class);

        assertThatThrownBy(() -> LearningGoal.of("goal-4", null, LearningGoalType.SHORT_TERM, "Title", "description",
                List.of(), LearningGoalPriority.MEDIUM, LearningGoalStatus.NOT_STARTED, LocalDate.now().plusDays(7)))
                .isInstanceOf(NullPointerException.class);

        assertThatThrownBy(() -> LearningGoal.of("goal-5", 1L, null, "Title", "description", List.of(),
                LearningGoalPriority.MEDIUM, LearningGoalStatus.NOT_STARTED, LocalDate.now().plusDays(7)))
                .isInstanceOf(NullPointerException.class);

        assertThatThrownBy(() -> LearningGoal.of("goal-6", 1L, LearningGoalType.SHORT_TERM, "Title", "description",
                List.of(), null, LearningGoalStatus.NOT_STARTED, LocalDate.now().plusDays(7)))
                .isInstanceOf(NullPointerException.class);

        assertThatThrownBy(() -> LearningGoal.of("goal-7", 1L, LearningGoalType.SHORT_TERM, "Title", "description",
                List.of(), LearningGoalPriority.MEDIUM, null, LocalDate.now().plusDays(7)))
                .isInstanceOf(NullPointerException.class);

        assertThatThrownBy(() -> LearningGoal.of("goal-8", 1L, LearningGoalType.SHORT_TERM, "Title", "description",
                List.of(), LearningGoalPriority.MEDIUM, LearningGoalStatus.NOT_STARTED, null))
                .isInstanceOf(NullPointerException.class);
    }
}
