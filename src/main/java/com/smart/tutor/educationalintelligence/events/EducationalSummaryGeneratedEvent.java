package com.smart.tutor.educationalintelligence.events;

public record EducationalSummaryGeneratedEvent(String profileId, Long studentId, int highlightCount)
        implements EducationalIntelligenceEvent {
}
