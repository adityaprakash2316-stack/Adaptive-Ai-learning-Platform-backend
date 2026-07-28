package com.smart.tutor.event;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;

/**
 * Feedback Event Publisher (Chapter 10E -- Feedback &amp; Reflection Engine).
 *
 * <p>Thin, one-method-per-event facade over Spring's {@link ApplicationEventPublisher} for the
 * five events named in the chapter brief's GENERATE EVENTS section -- mirrors {@code
 * InteractionEventPublisher}'s shape exactly from Chapter 10D, so nothing in the {@code feedback}
 * package depends on the Spring eventing API directly. Each {@code publishX} method also logs at
 * debug level, the same visibility convention {@code InteractionEventPublisher} and {@code
 * LessonEventPublisher} establish.
 *
 * <p><b>Wiring note:</b> {@code FeedbackService} does not yet call {@code publishX} below -- the
 * same intentional, documented gap {@code InteractionEventPublisher} itself flags relative to
 * {@code InteractionService} in Chapter 10D. This class is provided ready to be called with, for
 * example, {@code eventPublisher.publishGenerated(new FeedbackGeneratedEvent(...))}, once wiring
 * it into {@code FeedbackService#generate} is a reviewed, explicit follow-up change.
 */
@Component
public class FeedbackEventPublisher {

    private static final Logger log = LoggerFactory.getLogger(FeedbackEventPublisher.class);

    private final ApplicationEventPublisher publisher;

    public FeedbackEventPublisher(ApplicationEventPublisher publisher) {
        this.publisher = publisher;
    }

    public void publishStarted(FeedbackStartedEvent event) {
        log.debug("Feedback started: tutorSessionId={}, studentId={}, sessionId={}",
                event.tutorSessionId(), event.studentId(), event.sessionId());
        publisher.publishEvent(event);
    }

    public void publishGenerated(FeedbackGeneratedEvent event) {
        log.debug("Feedback generated: feedbackId={}, feedbackType={}, confidenceOverall={}",
                event.feedbackId(), event.feedbackType(), event.feedbackConfidenceOverall());
        publisher.publishEvent(event);
    }

    public void publishDelivered(FeedbackDeliveredEvent event) {
        log.debug("Feedback delivered: feedbackId={}, tutorSessionId={}", event.feedbackId(),
                event.tutorSessionId());
        publisher.publishEvent(event);
    }

    public void publishStored(FeedbackStoredEvent event) {
        log.debug("Feedback stored: feedbackId={}, historyRowId={}", event.feedbackId(), event.historyRowId());
        publisher.publishEvent(event);
    }

    public void publishCompleted(FeedbackCompletedEvent event) {
        log.debug("Feedback track completed: tutorSessionId={}, feedbackCount={}", event.tutorSessionId(),
                event.feedbackCount());
        publisher.publishEvent(event);
    }
}
