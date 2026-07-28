package com.smart.tutor.educationalintelligence.events;

/**
 * Marker interface implemented by every lifecycle event this engine publishes. Lets listeners
 * (audit trails, downstream sync jobs, the future Python ML backend hand-off pipeline) subscribe
 * to "anything happened to a profile" without knowing the concrete event types up front.
 */
public sealed interface EducationalIntelligenceEvent
        permits EducationalProfileCreatedEvent, EducationalProfileUpdatedEvent, EducationalSummaryGeneratedEvent {

    Long studentId();
}
