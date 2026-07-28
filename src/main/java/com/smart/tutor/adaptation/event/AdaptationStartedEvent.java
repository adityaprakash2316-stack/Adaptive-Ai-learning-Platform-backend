package com.smart.tutor.adaptation.event;

public record AdaptationStartedEvent(String tutorSessionId, Long studentId, Long sessionId) {
}
