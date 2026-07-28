package com.smart.tutor.personalization.event;

public record PersonalizationCompletedEvent(String profileId, Long studentId) {
}
