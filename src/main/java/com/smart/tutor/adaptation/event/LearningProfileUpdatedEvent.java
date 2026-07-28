package com.smart.tutor.adaptation.event;

public record LearningProfileUpdatedEvent(Long studentId, String tutorSessionId,
                                           double motivationScoreAfter, double persistenceScoreAfter) {
}
