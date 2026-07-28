package com.smart.tutor.learningpath.event;

public record LearningPathGeneratedEvent(String learningPathId, Long studentId, int goalCount, int milestoneCount) {
}
