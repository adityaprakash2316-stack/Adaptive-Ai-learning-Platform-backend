package com.smart.tutor.learningpath.event;

public record LearningGoalCreatedEvent(String learningPathId, Long studentId, String goalId, String goalType) {
}
