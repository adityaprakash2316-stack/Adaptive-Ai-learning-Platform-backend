package com.smart.tutor.adaptation.event;

public record KnowledgeGraphUpdatedEvent(Long studentId, String tutorSessionId, int edgesTouched) {
}
