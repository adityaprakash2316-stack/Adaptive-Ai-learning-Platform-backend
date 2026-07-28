package com.smart.tutor.difficulty.event;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;

@Component
public class DifficultyEventPublisher {

    private static final Logger log = LoggerFactory.getLogger(DifficultyEventPublisher.class);

    private final ApplicationEventPublisher publisher;

    public DifficultyEventPublisher(ApplicationEventPublisher publisher) {
        this.publisher = publisher;
    }

    public void publishStarted(DifficultyEvaluationStartedEvent event) {
        log.debug("Difficulty evaluation started: studentId={}", event.studentId());
        publisher.publishEvent(event);
    }

    public void publishCalculated(DifficultyCalculatedEvent event) {
        log.debug("Difficulty calculated: difficultyId={}, studentId={}, recommendedDifficulty={}",
                event.difficultyId(), event.studentId(), event.recommendedDifficulty());
        publisher.publishEvent(event);
    }

    public void publishStored(DifficultyStoredEvent event) {
        log.debug("Difficulty stored: difficultyId={}, studentId={}", event.difficultyId(), event.studentId());
        publisher.publishEvent(event);
    }

    public void publishCompleted(DifficultyCompletedEvent event) {
        log.debug("Difficulty evaluation completed: difficultyId={}, studentId={}", event.difficultyId(),
                event.studentId());
        publisher.publishEvent(event);
    }
}
