package com.smart.tutor.learningpath;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

public record LearningPathResult(
        String learningPathId,
        Long studentId,
        List<LearningGoal> learningGoals,
        LearningRoadmap learningRoadmap,
        List<LearningMilestone> milestones,
        List<LearningGoalProgress> progressTargets,
        List<String> priorityOrder,
        LocalDate expectedCompletionTimeline,
        LearningPathSummary learningSummary,
        LocalDateTime timestamp) {

    public LearningPathResult {
        Objects.requireNonNull(learningPathId, "learningPathId");
        Objects.requireNonNull(studentId, "studentId");
        Objects.requireNonNull(learningRoadmap, "learningRoadmap");
        Objects.requireNonNull(expectedCompletionTimeline, "expectedCompletionTimeline");
        Objects.requireNonNull(learningSummary, "learningSummary");
        Objects.requireNonNull(timestamp, "timestamp");
        learningGoals = learningGoals == null ? List.of() : List.copyOf(learningGoals);
        milestones = milestones == null ? List.of() : List.copyOf(milestones);
        progressTargets = progressTargets == null ? List.of() : List.copyOf(progressTargets);
        priorityOrder = priorityOrder == null ? List.of() : List.copyOf(priorityOrder);
    }

    public static LearningPathResult of(String learningPathId, Long studentId, List<LearningGoal> learningGoals,
                                         LearningRoadmap learningRoadmap, List<LearningMilestone> milestones,
                                         List<LearningGoalProgress> progressTargets, List<String> priorityOrder,
                                         LocalDate expectedCompletionTimeline, LearningPathSummary learningSummary) {
        return new LearningPathResult(learningPathId, studentId, learningGoals, learningRoadmap, milestones,
                progressTargets, priorityOrder, expectedCompletionTimeline, learningSummary, LocalDateTime.now());
    }
}
