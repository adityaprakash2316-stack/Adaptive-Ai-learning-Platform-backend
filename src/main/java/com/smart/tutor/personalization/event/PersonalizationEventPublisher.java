package com.smart.tutor.personalization.event;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;

@Component
public class PersonalizationEventPublisher {

    private static final Logger log = LoggerFactory.getLogger(PersonalizationEventPublisher.class);

    private final ApplicationEventPublisher publisher;

    public PersonalizationEventPublisher(ApplicationEventPublisher publisher) {
        this.publisher = publisher;
    }

    public void publishStarted(PersonalizationStartedEvent event) {
        log.debug("Personalization started: studentId={}", event.studentId());
        publisher.publishEvent(event);
    }

    public void publishProfileGenerated(PersonalizationProfileGeneratedEvent event) {
        log.debug("Personalization profile generated: profileId={}, studentId={}, preferenceCount={}",
                event.profileId(), event.studentId(), event.preferenceCount());
        publisher.publishEvent(event);
    }

    public void publishStored(PersonalizationStoredEvent event) {
        log.debug("Personalization stored: profileId={}, studentId={}", event.profileId(), event.studentId());
        publisher.publishEvent(event);
    }

    public void publishCompleted(PersonalizationCompletedEvent event) {
        log.debug("Personalization completed: profileId={}, studentId={}", event.profileId(), event.studentId());
        publisher.publishEvent(event);
    }
}
