package com.smart.tutor.learningpath;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class LearningMilestoneTest {

    @Test
    void ofHoldsProvidedValues() {
        LocalDate targetDate = LocalDate.now().plusDays(7);
        LearningMilestone milestone = LearningMilestone.of("milestone-1", "goal-1", "Title", List.of("Loops"),
                targetDate, LearningGoalStatus.NOT_STARTED);

        assertThat(milestone.milestoneId()).isEqualTo("milestone-1");
        assertThat(milestone.goalId()).isEqualTo("goal-1");
        assertThat(milestone.requiredConcepts()).containsExactly("Loops");
        assertThat(milestone.targetDate()).isEqualTo(targetDate);
        assertThat(milestone.status()).isEqualTo(LearningGoalStatus.NOT_STARTED);
    }

    @Test
    void constructorDefaultsNullRequiredConceptsToEmpty() {
        LearningMilestone milestone = LearningMilestone.of("milestone-2", "goal-2", "Title", null,
                LocalDate.now().plusDays(7), LearningGoalStatus.NOT_STARTED);

        assertThat(milestone.requiredConcepts()).isEmpty();
    }

    @Test
    void constructorRejectsNullRequiredFields() {
        LocalDate date = LocalDate.now().plusDays(7);

        assertThatThrownBy(() -> LearningMilestone.of(null, "goal-3", "Title", List.of(), date,
                LearningGoalStatus.NOT_STARTED)).isInstanceOf(NullPointerException.class);

        assertThatThrownBy(() -> LearningMilestone.of("milestone-3", null, "Title", List.of(), date,
                LearningGoalStatus.NOT_STARTED)).isInstanceOf(NullPointerException.class);

        assertThatThrownBy(() -> LearningMilestone.of("milestone-4", "goal-4", null, List.of(), date,
                LearningGoalStatus.NOT_STARTED)).isInstanceOf(NullPointerException.class);

        assertThatThrownBy(() -> LearningMilestone.of("milestone-5", "goal-5", "Title", List.of(), null,
                LearningGoalStatus.NOT_STARTED)).isInstanceOf(NullPointerException.class);

        assertThatThrownBy(() -> LearningMilestone.of("milestone-6", "goal-6", "Title", List.of(), date, null))
                .isInstanceOf(NullPointerException.class);
    }
}
