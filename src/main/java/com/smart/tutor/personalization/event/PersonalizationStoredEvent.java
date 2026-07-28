package com.smart.tutor.personalization.event;

public record PersonalizationStoredEvent(String profileId, Long studentId) {
}
