package com.smart.tutor.learningpath;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class MilestonePlannerTest {

    private final MilestonePlanner planner = new MilestonePlanner();

    @Test
    void planSplitsConceptsIntoGroupedMilestones() {
        LearningGoal goal = LearningGoal.of("goal-1", 1L, LearningGoalType.WEEKLY, "Weekly Goal", "description",
                List.of("Loops", "Arrays", "Recursion", "Pointers", "Strings"), LearningGoalPriority.MEDIUM,
                LearningGoalStatus.NOT_STARTED, LocalDate.now().plusDays(7));

        List<LearningMilestone> milestones = planner.plan(goal);

        assertThat(milestones).hasSize(3);
        assertThat(milestones.get(0).requiredConcepts()).containsExactly("Loops", "Arrays");
        assertThat(milestones.get(2).requiredConcepts()).containsExactly("Strings");
    }

    @Test
    void planReturnsSingleCheckpointWhenNoConcepts() {
        LearningGoal goal = LearningGoal.of("goal-2", 1L, LearningGoalType.SHORT_TERM, "Short Term Goal",
                "description", List.of(), LearningGoalPriority.LOW, LearningGoalStatus.NOT_STARTED,
                LocalDate.now().plusDays(7));

        List<LearningMilestone> milestones = planner.plan(goal);

        assertThat(milestones).hasSize(1);
        assertThat(milestones.get(0).requiredConcepts()).isEmpty();
    }

    @Test
    void milestoneTargetDatesNeverExceedGoalTargetDate() {
        LocalDate targetDate = LocalDate.now().plusDays(2);
        LearningGoal goal = LearningGoal.of("goal-3", 1L, LearningGoalType.SHORT_TERM, "Short Term Goal",
                "description", List.of("Loops", "Arrays", "Recursion", "Pointers"), LearningGoalPriority.HIGH,
                LearningGoalStatus.NOT_STARTED, targetDate);

        List<LearningMilestone> milestones = planner.plan(goal);

        assertThat(milestones).allMatch(milestone -> !milestone.targetDate().isAfter(targetDate));
    }

    @Test
    void milestoneIdsAreDerivedFromGoalId() {
        LearningGoal goal = LearningGoal.of("goal-4", 1L, LearningGoalType.MONTHLY, "Monthly Goal", "description",
                List.of("Loops", "Arrays"), LearningGoalPriority.MEDIUM, LearningGoalStatus.NOT_STARTED,
                LocalDate.now().plusDays(30));

        List<LearningMilestone> milestones = planner.plan(goal);

        assertThat(milestones.get(0).milestoneId()).isEqualTo("goal-4-milestone-1");
        assertThat(milestones.get(0).goalId()).isEqualTo("goal-4");
    }

    @Test
    void planRejectsNullGoal() {
        assertThatThrownBy(() -> planner.plan(null)).isInstanceOf(NullPointerException.class);
    }
}
