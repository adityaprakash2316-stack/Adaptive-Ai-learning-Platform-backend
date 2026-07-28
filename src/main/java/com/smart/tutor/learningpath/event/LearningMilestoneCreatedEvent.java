package com.smart.tutor.learningpath.event;

public record LearningMilestoneCreatedEvent(String learningPathId, Long studentId, String milestoneId,
                                             String goalId) {
}
