package com.smart.tutor.knowledgegap.event;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;

@Component
public class KnowledgeGapEventPublisher {

    private static final Logger log = LoggerFactory.getLogger(KnowledgeGapEventPublisher.class);

    private final ApplicationEventPublisher publisher;

    public KnowledgeGapEventPublisher(ApplicationEventPublisher publisher) {
        this.publisher = publisher;
    }

    public void publishStarted(KnowledgeGapDetectionStartedEvent event) {
        log.debug("Knowledge gap detection started: studentId={}", event.studentId());
        publisher.publishEvent(event);
    }

    public void publishDetected(KnowledgeGapDetectedEvent event) {
        log.debug("Knowledge gap detected: gapId={}, studentId={}, gapCount={}", event.gapId(), event.studentId(),
                event.gapCount());
        publisher.publishEvent(event);
    }

    public void publishStored(KnowledgeGapStoredEvent event) {
        log.debug("Knowledge gap stored: gapId={}, studentId={}", event.gapId(), event.studentId());
        publisher.publishEvent(event);
    }

    public void publishCompleted(KnowledgeGapCompletedEvent event) {
        log.debug("Knowledge gap detection completed: gapId={}, studentId={}", event.gapId(), event.studentId());
        publisher.publishEvent(event);
    }
}
