package com.smart.tutor.learningpath;

import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Component
public class MilestonePlanner {

    private static final int CONCEPTS_PER_MILESTONE = 2;

    public List<LearningMilestone> plan(LearningGoal goal) {
        Objects.requireNonNull(goal, "goal");
        List<LearningMilestone> milestones = new ArrayList<>();

        if (goal.targetConcepts().isEmpty()) {
            milestones.add(LearningMilestone.of(goal.goalId() + "-milestone-1", goal.goalId(),
                    goal.title() + " Checkpoint", List.of(), goal.targetDate(), LearningGoalStatus.NOT_STARTED));
            return List.copyOf(milestones);
        }

        long totalDays = Math.max(1, ChronoUnit.DAYS.between(LocalDate.now(), goal.targetDate()));
        int totalMilestones = (int) Math.ceil(goal.targetConcepts().size() / (double) CONCEPTS_PER_MILESTONE);
        long daysPerMilestone = Math.max(1, totalDays / Math.max(1, totalMilestones));

        int index = 1;
        for (int i = 0; i < goal.targetConcepts().size(); i += CONCEPTS_PER_MILESTONE) {
            List<String> slice = goal.targetConcepts().subList(i,
                    Math.min(i + CONCEPTS_PER_MILESTONE, goal.targetConcepts().size()));
            LocalDate targetDate = LocalDate.now().plusDays(daysPerMilestone * index);
            if (targetDate.isAfter(goal.targetDate())) {
                targetDate = goal.targetDate();
            }
            milestones.add(LearningMilestone.of(goal.goalId() + "-milestone-" + index, goal.goalId(),
                    goal.title() + " Milestone " + index, List.copyOf(slice), targetDate,
                    LearningGoalStatus.NOT_STARTED));
            index++;
        }

        return List.copyOf(milestones);
    }
}
