package com.smart.tutor.event;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;

/**
 * Lesson Event Publisher (Chapter 10C -- Lesson Delivery Engine).
 *
 * <p>Thin, one-method-per-event facade over Spring's {@link ApplicationEventPublisher} for the
 * five events named in the chapter brief's GENERATE EVENTS section -- mirrors {@code
 * ConversationEventPublisher}'s shape exactly from Chapter 10B, so nothing in the {@code lesson}
 * package depends on the Spring eventing API directly. Each {@code publishX} method also logs at
 * debug level, the same visibility convention {@code ConversationEventPublisher} establishes.
 *
 * <p><b>Wiring note:</b> {@code LessonDeliveryService} (delivered in this chapter's first batch)
 * is already-completed work and is not rewritten here -- per the chapter's "Never rewrite
 * completed modules" instruction, none of its methods are modified to call {@code publishX}
 * below. This is the same intentional, documented gap {@code ConversationEventPublisher} itself
 * flags relative to {@code ConversationService} in Chapter 10B: this class is provided ready to
 * be called with, for example, {@code eventPublisher.publishStarted(new
 * LessonStartedEvent(...))}, once wiring it into {@code LessonDeliveryService} is a reviewed,
 * explicit follow-up change.
 */
@Component
public class LessonEventPublisher {

    private static final Logger log = LoggerFactory.getLogger(LessonEventPublisher.class);

    private final ApplicationEventPublisher publisher;

    public LessonEventPublisher(ApplicationEventPublisher publisher) {
        this.publisher = publisher;
    }

    public void publishStarted(LessonStartedEvent event) {
        log.debug("Lesson delivery started: lessonId={}, tutorSessionId={}, studentId={}",
                event.lessonId(), event.tutorSessionId(), event.studentId());
        publisher.publishEvent(event);
    }

    public void publishRendered(LessonRenderedEvent event) {
        log.debug("Lesson rendered: lessonId={}, lessonType={}, deliveryNumber={}",
                event.lessonId(), event.lessonType(), event.deliveryNumber());
        publisher.publishEvent(event);
    }

    public void publishCompleted(LessonCompletedEvent event) {
        log.debug("Lesson delivery completed: lessonId={}, deliveryNumber={}",
                event.lessonId(), event.deliveryNumber());
        publisher.publishEvent(event);
    }

    public void publishStored(LessonStoredEvent event) {
        log.debug("Lesson stored: lessonId={}, historyRowId={}",
                event.lessonId(), event.historyRowId());
        publisher.publishEvent(event);
    }

    public void publishAudited(LessonAuditedEvent event) {
        log.debug("Lesson audited: tutorSessionId={}, deliveryCount={}",
                event.tutorSessionId(), event.deliveryCount());
        publisher.publishEvent(event);
    }
}
