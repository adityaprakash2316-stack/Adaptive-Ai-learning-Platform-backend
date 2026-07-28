package com.smart.tutor.event;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;

/**
 * Conversation Event Publisher (Chapter 10B -- Conversation Engine).
 *
 * <p>Thin, one-method-per-event facade over Spring's {@link ApplicationEventPublisher} for the
 * five events named in the chapter brief's GENERATE EVENTS section -- mirrors {@code
 * TutorEventPublisher}'s shape exactly from Chapter 10A, so nothing in the {@code conversation}
 * package depends on the Spring eventing API directly. Each {@code publishX} method also logs at
 * debug level, the same visibility convention {@code TutorEventPublisher} establishes.
 *
 * <p><b>Wiring note:</b> {@code ConversationService} (delivered in this chapter's first batch) is
 * already-completed work and is not rewritten here -- per the chapter's "Never rewrite completed
 * modules" instruction, none of its methods are modified to call {@code publishX} below. This is
 * the same intentional, documented gap {@code TutorEventPublisher} itself flags relative to {@code
 * AdaptiveTutorService} in Chapter 10A: this class is provided ready to be called with, for
 * example, {@code eventPublisher.publishStarted(new ConversationStartedEvent(...))}, once wiring
 * it into {@code ConversationService} is a reviewed, explicit follow-up change.
 */
@Component
public class ConversationEventPublisher {

    private static final Logger log = LoggerFactory.getLogger(ConversationEventPublisher.class);

    private final ApplicationEventPublisher publisher;

    public ConversationEventPublisher(ApplicationEventPublisher publisher) {
        this.publisher = publisher;
    }

    public void publishStarted(ConversationStartedEvent event) {
        log.debug("Conversation started: conversationId={}, tutorSessionId={}, studentId={}",
                event.conversationId(), event.tutorSessionId(), event.studentId());
        publisher.publishEvent(event);
    }

    public void publishMessageGenerated(ConversationMessageGeneratedEvent event) {
        log.debug("Conversation message generated: conversationId={}, messageType={}, turnNumber={}",
                event.conversationId(), event.messageType(), event.turnNumber());
        publisher.publishEvent(event);
    }

    public void publishPaused(ConversationPausedEvent event) {
        log.debug("Conversation paused: conversationId={}, turnNumber={}",
                event.conversationId(), event.turnNumber());
        publisher.publishEvent(event);
    }

    public void publishResumed(ConversationResumedEvent event) {
        log.debug("Conversation resumed: conversationId={}, turnNumber={}",
                event.conversationId(), event.turnNumber());
        publisher.publishEvent(event);
    }

    public void publishCompleted(ConversationCompletedEvent event) {
        log.debug("Conversation completed: conversationId={}, turnNumber={}",
                event.conversationId(), event.turnNumber());
        publisher.publishEvent(event);
    }
}
