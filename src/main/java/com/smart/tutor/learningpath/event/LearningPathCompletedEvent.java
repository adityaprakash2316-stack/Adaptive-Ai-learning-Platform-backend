package com.smart.tutor.learningpath.event;

public record LearningPathCompletedEvent(String learningPathId, Long studentId) {
}
