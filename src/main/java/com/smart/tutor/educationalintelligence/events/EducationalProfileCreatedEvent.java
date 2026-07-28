package com.smart.tutor.educationalintelligence.events;

public record EducationalProfileCreatedEvent(String profileId, Long studentId, double educationalScoreValue)
        implements EducationalIntelligenceEvent {
}
