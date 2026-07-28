package com.smart.tutor.event;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;

/**
 * Interaction Event Publisher (Chapter 10D -- Student Interaction Engine).
 *
 * <p>Thin, one-method-per-event facade over Spring's {@link ApplicationEventPublisher} for the
 * five events named in the chapter brief's GENERATE EVENTS section -- mirrors {@code
 * LessonEventPublisher}'s shape exactly from Chapter 10C, so nothing in the {@code interaction}
 * package depends on the Spring eventing API directly. Each {@code publishX} method also logs at
 * debug level, the same visibility convention {@code LessonEventPublisher} and {@code
 * ConversationEventPublisher} establish.
 *
 * <p><b>Wiring note:</b> {@code InteractionService} (delivered across this chapter's first two
 * batches) is already-completed work and is not rewritten here to call {@code publishX} below --
 * per the chapter's "Never rewrite completed modules" instruction, and the same intentional,
 * documented gap {@code LessonEventPublisher} itself flags relative to {@code
 * LessonDeliveryService} in Chapter 10C. This class is provided ready to be called with, for
 * example, {@code eventPublisher.publishEvaluated(new InteractionEvaluatedEvent(...))}, once
 * wiring it into {@code InteractionService#coordinate} is a reviewed, explicit follow-up change.
 */
@Component
public class InteractionEventPublisher {

    private static final Logger log = LoggerFactory.getLogger(InteractionEventPublisher.class);

    private final ApplicationEventPublisher publisher;

    public InteractionEventPublisher(ApplicationEventPublisher publisher) {
        this.publisher = publisher;
    }

    public void publishStarted(StudentInteractionStartedEvent event) {
        log.debug("Student interaction started: tutorSessionId={}, studentId={}, sessionId={}",
                event.tutorSessionId(), event.studentId(), event.sessionId());
        publisher.publishEvent(event);
    }

    public void publishResponseReceived(StudentResponseReceivedEvent event) {
        log.debug("Student response received: tutorSessionId={}, currentExecutionStep={}, skipped={}",
                event.tutorSessionId(), event.currentExecutionStep(), event.skipped());
        publisher.publishEvent(event);
    }

    public void publishEvaluated(InteractionEvaluatedEvent event) {
        log.debug("Interaction evaluated: interactionId={}, correctness={}, interactionScore={}",
                event.interactionId(), event.correctness(), event.interactionScore());
        publisher.publishEvent(event);
    }

    public void publishStored(InteractionStoredEvent event) {
        log.debug("Interaction stored: interactionId={}, historyRowId={}",
                event.interactionId(), event.historyRowId());
        publisher.publishEvent(event);
    }

    public void publishCompleted(InteractionCompletedEvent event) {
        log.debug("Interaction track completed: tutorSessionId={}, interactionCount={}",
                event.tutorSessionId(), event.interactionCount());
        publisher.publishEvent(event);
    }
}
