package com.smart.tutor.learningpath;

import java.time.LocalDate;
import java.util.List;
import java.util.Objects;

public record GoalRecommendation(
        List<LearningGoal> goals,
        LearningRoadmap roadmap,
        List<LearningMilestone> milestones,
        List<LearningGoalProgress> progressTargets,
        List<String> priorityOrder,
        LocalDate expectedCompletionDate,
        String explanation) {

    public GoalRecommendation {
        Objects.requireNonNull(roadmap, "roadmap");
        Objects.requireNonNull(expectedCompletionDate, "expectedCompletionDate");
        Objects.requireNonNull(explanation, "explanation");
        goals = goals == null ? List.of() : List.copyOf(goals);
        milestones = milestones == null ? List.of() : List.copyOf(milestones);
        progressTargets = progressTargets == null ? List.of() : List.copyOf(progressTargets);
        priorityOrder = priorityOrder == null ? List.of() : List.copyOf(priorityOrder);
    }

    public static GoalRecommendation of(List<LearningGoal> goals, LearningRoadmap roadmap,
                                         List<LearningMilestone> milestones,
                                         List<LearningGoalProgress> progressTargets, List<String> priorityOrder,
                                         LocalDate expectedCompletionDate, String explanation) {
        return new GoalRecommendation(goals, roadmap, milestones, progressTargets, priorityOrder,
                expectedCompletionDate, explanation);
    }
}
