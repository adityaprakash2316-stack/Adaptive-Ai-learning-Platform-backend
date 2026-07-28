package com.smart.tutor.adaptation.event;

public record AdaptationCompletedEvent(String adaptationId, String tutorSessionId, Long studentId) {
}
