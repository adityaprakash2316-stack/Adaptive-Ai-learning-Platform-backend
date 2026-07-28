package com.smart.tutor.recommendation.event;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;

@Component
public class RecommendationEventPublisher {

    private static final Logger log = LoggerFactory.getLogger(RecommendationEventPublisher.class);

    private final ApplicationEventPublisher publisher;

    public RecommendationEventPublisher(ApplicationEventPublisher publisher) {
        this.publisher = publisher;
    }

    public void publishStarted(RecommendationStartedEvent event) {
        log.debug("Recommendation started: studentId={}", event.studentId());
        publisher.publishEvent(event);
    }

    public void publishGenerated(RecommendationGeneratedEvent event) {
        log.debug("Recommendation generated: recommendationId={}, studentId={}, itemCount={}",
                event.recommendationId(), event.studentId(), event.itemCount());
        publisher.publishEvent(event);
    }

    public void publishStored(RecommendationStoredEvent event) {
        log.debug("Recommendation stored: recommendationId={}, studentId={}", event.recommendationId(),
                event.studentId());
        publisher.publishEvent(event);
    }

    public void publishCompleted(RecommendationCompletedEvent event) {
        log.debug("Recommendation completed: recommendationId={}, studentId={}", event.recommendationId(),
                event.studentId());
        publisher.publishEvent(event);
    }
}
