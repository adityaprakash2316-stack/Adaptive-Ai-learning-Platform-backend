package com.smart.tutor.adaptation.event;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;

@Component
public class AdaptationEventPublisher {

    private static final Logger log = LoggerFactory.getLogger(AdaptationEventPublisher.class);

    private final ApplicationEventPublisher publisher;

    public AdaptationEventPublisher(ApplicationEventPublisher publisher) {
        this.publisher = publisher;
    }

    public void publishStarted(AdaptationStartedEvent event) {
        log.debug("Adaptation started: tutorSessionId={}, studentId={}", event.tutorSessionId(), event.studentId());
        publisher.publishEvent(event);
    }

    public void publishLearningProfileUpdated(LearningProfileUpdatedEvent event) {
        log.debug("Learning profile updated: studentId={}, tutorSessionId={}", event.studentId(), event.tutorSessionId());
        publisher.publishEvent(event);
    }

    public void publishMemoryUpdated(MemoryUpdatedEvent event) {
        log.debug("Memory updated: studentId={}, tutorSessionId={}", event.studentId(), event.tutorSessionId());
        publisher.publishEvent(event);
    }

    public void publishKnowledgeGraphUpdated(KnowledgeGraphUpdatedEvent event) {
        log.debug("Knowledge graph updated: studentId={}, edgesTouched={}", event.studentId(), event.edgesTouched());
        publisher.publishEvent(event);
    }

    public void publishFeatureStoreUpdated(FeatureStoreUpdatedEvent event) {
        log.debug("Feature store updated: studentId={}, featureStoreId={}", event.studentId(), event.featureStoreId());
        publisher.publishEvent(event);
    }

    public void publishCompleted(AdaptationCompletedEvent event) {
        log.debug("Adaptation completed: adaptationId={}, tutorSessionId={}", event.adaptationId(), event.tutorSessionId());
        publisher.publishEvent(event);
    }
}
