package com.smart.tutor.learningpath;

import java.time.LocalDate;
import java.util.List;
import java.util.Objects;

public record LearningMilestone(String milestoneId, String goalId, String title, List<String> requiredConcepts,
                                 LocalDate targetDate, LearningGoalStatus status) {

    public LearningMilestone {
        Objects.requireNonNull(milestoneId, "milestoneId");
        Objects.requireNonNull(goalId, "goalId");
        Objects.requireNonNull(title, "title");
        Objects.requireNonNull(targetDate, "targetDate");
        Objects.requireNonNull(status, "status");
        requiredConcepts = requiredConcepts == null ? List.of() : List.copyOf(requiredConcepts);
    }

    public static LearningMilestone of(String milestoneId, String goalId, String title,
                                        List<String> requiredConcepts, LocalDate targetDate,
                                        LearningGoalStatus status) {
        return new LearningMilestone(milestoneId, goalId, title, requiredConcepts, targetDate, status);
    }
}
