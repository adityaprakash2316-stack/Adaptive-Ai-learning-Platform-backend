package com.smart.tutor.reflection.event;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;

@Component
public class ReflectionEventPublisher {

    private static final Logger log = LoggerFactory.getLogger(ReflectionEventPublisher.class);

    private final ApplicationEventPublisher publisher;

    public ReflectionEventPublisher(ApplicationEventPublisher publisher) {
        this.publisher = publisher;
    }

    public void publishStarted(ReflectionStartedEvent event) {
        log.debug("Reflection started: studentId={}", event.studentId());
        publisher.publishEvent(event);
    }

    public void publishGenerated(ReflectionGeneratedEvent event) {
        log.debug("Reflection generated: reflectionId={}, studentId={}, reflectionScoreValue={}",
                event.reflectionId(), event.studentId(), event.reflectionScoreValue());
        publisher.publishEvent(event);
    }

    public void publishStored(ReflectionStoredEvent event) {
        log.debug("Reflection stored: reflectionId={}, studentId={}", event.reflectionId(), event.studentId());
        publisher.publishEvent(event);
    }

    public void publishCompleted(ReflectionCompletedEvent event) {
        log.debug("Reflection completed: reflectionId={}, studentId={}", event.reflectionId(), event.studentId());
        publisher.publishEvent(event);
    }
}
