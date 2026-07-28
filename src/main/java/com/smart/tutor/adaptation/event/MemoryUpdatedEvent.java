package com.smart.tutor.adaptation.event;

public record MemoryUpdatedEvent(Long studentId, String tutorSessionId, String adaptationState) {
}
