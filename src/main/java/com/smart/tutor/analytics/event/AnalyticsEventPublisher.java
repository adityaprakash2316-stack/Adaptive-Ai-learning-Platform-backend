package com.smart.tutor.analytics.event;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;

@Component
public class AnalyticsEventPublisher {

    private static final Logger log = LoggerFactory.getLogger(AnalyticsEventPublisher.class);

    private final ApplicationEventPublisher publisher;

    public AnalyticsEventPublisher(ApplicationEventPublisher publisher) {
        this.publisher = publisher;
    }

    public void publishStarted(AnalyticsStartedEvent event) {
        log.debug("Analytics started: studentId={}", event.studentId());
        publisher.publishEvent(event);
    }

    public void publishGenerated(AnalyticsGeneratedEvent event) {
        log.debug("Analytics generated: analyticsId={}, studentId={}, insightCount={}",
                event.analyticsId(), event.studentId(), event.insightCount());
        publisher.publishEvent(event);
    }

    public void publishStored(AnalyticsStoredEvent event) {
        log.debug("Analytics stored: analyticsId={}, studentId={}", event.analyticsId(), event.studentId());
        publisher.publishEvent(event);
    }

    public void publishCompleted(AnalyticsCompletedEvent event) {
        log.debug("Analytics completed: analyticsId={}, studentId={}", event.analyticsId(), event.studentId());
        publisher.publishEvent(event);
    }
}
