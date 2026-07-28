package com.smart.tutor.learningpath.dto;

import com.smart.tutor.learningpath.LearningGoal;
import com.smart.tutor.learningpath.LearningGoalProgress;
import com.smart.tutor.learningpath.LearningMilestone;
import com.smart.tutor.learningpath.LearningRoadmap;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

public record LearningPathDTO(
        String learningPathId,
        Long studentId,
        List<LearningGoal> learningGoals,
        LearningRoadmap learningRoadmap,
        List<LearningMilestone> milestones,
        List<LearningGoalProgress> progressTargets,
        List<String> priorityOrder,
        LocalDate expectedCompletionTimeline,
        String headline,
        List<String> highlights,
        LocalDateTime timestamp) {

    public LearningPathDTO {
        Objects.requireNonNull(learningPathId, "learningPathId");
        Objects.requireNonNull(studentId, "studentId");
        Objects.requireNonNull(learningRoadmap, "learningRoadmap");
        Objects.requireNonNull(expectedCompletionTimeline, "expectedCompletionTimeline");
        Objects.requireNonNull(headline, "headline");
        Objects.requireNonNull(timestamp, "timestamp");
        learningGoals = learningGoals == null ? List.of() : List.copyOf(learningGoals);
        milestones = milestones == null ? List.of() : List.copyOf(milestones);
        progressTargets = progressTargets == null ? List.of() : List.copyOf(progressTargets);
        priorityOrder = priorityOrder == null ? List.of() : List.copyOf(priorityOrder);
        highlights = highlights == null ? List.of() : List.copyOf(highlights);
    }
}
