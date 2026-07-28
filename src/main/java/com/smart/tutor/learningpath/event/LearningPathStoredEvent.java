package com.smart.tutor.learningpath.event;

public record LearningPathStoredEvent(String learningPathId, Long studentId) {
}
