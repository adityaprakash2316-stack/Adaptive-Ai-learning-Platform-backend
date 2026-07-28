package com.smart.tutor.personalization.event;

public record PersonalizationProfileGeneratedEvent(String profileId, Long studentId, int preferenceCount) {
}
