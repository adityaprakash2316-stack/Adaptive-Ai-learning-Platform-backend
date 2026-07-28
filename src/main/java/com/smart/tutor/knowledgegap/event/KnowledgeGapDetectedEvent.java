package com.smart.tutor.knowledgegap.event;

public record KnowledgeGapDetectedEvent(String gapId, Long studentId, int gapCount) {
}
