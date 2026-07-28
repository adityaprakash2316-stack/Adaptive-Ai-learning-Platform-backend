package com.smart.tutor.educationalintelligence.events;

public record EducationalProfileUpdatedEvent(String profileId, Long studentId, double educationalScoreValue,
                                               double previousEducationalScoreValue)
        implements EducationalIntelligenceEvent {
}
