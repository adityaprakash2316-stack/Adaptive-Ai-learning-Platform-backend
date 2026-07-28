package com.smart.tutor.educationalintelligence.events;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;

@Component
public class EducationalIntelligenceEventPublisher {

    private static final Logger log = LoggerFactory.getLogger(EducationalIntelligenceEventPublisher.class);

    private final ApplicationEventPublisher publisher;

    public EducationalIntelligenceEventPublisher(ApplicationEventPublisher publisher) {
        this.publisher = publisher;
    }

    public void publishCreated(EducationalProfileCreatedEvent event) {
        log.debug("Educational profile created: profileId={}, studentId={}, educationalScoreValue={}",
                event.profileId(), event.studentId(), event.educationalScoreValue());
        publisher.publishEvent(event);
    }

    public void publishUpdated(EducationalProfileUpdatedEvent event) {
        log.debug("Educational profile updated: profileId={}, studentId={}, educationalScoreValue={}, "
                        + "previousEducationalScoreValue={}", event.profileId(), event.studentId(),
                event.educationalScoreValue(), event.previousEducationalScoreValue());
        publisher.publishEvent(event);
    }

    public void publishSummaryGenerated(EducationalSummaryGeneratedEvent event) {
        log.debug("Educational summary generated: profileId={}, studentId={}, highlightCount={}",
                event.profileId(), event.studentId(), event.highlightCount());
        publisher.publishEvent(event);
    }
}
