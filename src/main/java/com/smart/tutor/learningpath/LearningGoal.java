package com.smart.tutor.learningpath;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

public record LearningGoal(
        String goalId,
        Long studentId,
        LearningGoalType type,
        String title,
        String description,
        List<String> targetConcepts,
        LearningGoalPriority priority,
        LearningGoalStatus status,
        LocalDate targetDate,
        LocalDateTime createdAt) {

    public LearningGoal {
        Objects.requireNonNull(goalId, "goalId");
        Objects.requireNonNull(studentId, "studentId");
        Objects.requireNonNull(type, "type");
        Objects.requireNonNull(title, "title");
        Objects.requireNonNull(description, "description");
        Objects.requireNonNull(priority, "priority");
        Objects.requireNonNull(status, "status");
        Objects.requireNonNull(targetDate, "targetDate");
        Objects.requireNonNull(createdAt, "createdAt");
        if (title.isBlank()) {
            throw new IllegalArgumentException("title must not be blank");
        }
        targetConcepts = targetConcepts == null ? List.of() : List.copyOf(targetConcepts);
    }

    public static LearningGoal of(String goalId, Long studentId, LearningGoalType type, String title,
                                   String description, List<String> targetConcepts, LearningGoalPriority priority,
                                   LearningGoalStatus status, LocalDate targetDate) {
        return new LearningGoal(goalId, studentId, type, title, description, targetConcepts, priority, status,
                targetDate, LocalDateTime.now());
    }
}
