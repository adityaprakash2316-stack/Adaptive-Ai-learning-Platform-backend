package com.smart.tutor.event;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;

/**
 * Tutor Event Publisher (Chapter 10A -- Adaptive Tutor Core).
 *
 * <p>Thin, one-method-per-event facade over Spring's {@link ApplicationEventPublisher} for the
 * seven events named in the chapter brief's GENERATE EVENTS section -- mirrors {@code
 * ExecutionEventPublisher}'s shape exactly, so nothing in the {@code adaptive} package depends on
 * the Spring eventing API directly. Each {@code publishX} method also logs at debug level, the
 * same visibility convention {@code ExecutionEventPublisher} establishes.
 *
 * <p><b>Wiring note:</b> {@code AdaptiveTutorService} (Batch 1) does not yet call any of these
 * {@code publishX} methods -- the same intentional, documented gap {@code ExecutionAuditService}
 * flags relative to {@code ExecutionPlanService} in Chapter 9F. {@code AdaptiveTutorService} is
 * already-delivered, completed work from this chapter's first batch and is not rewritten here;
 * this class is provided ready to be called with, for example, {@code
 * eventPublisher.publishStarted(new TutorSessionStartedEvent(...))} once that wiring is a
 * reviewed, explicit follow-up change to {@code AdaptiveTutorService}.
 */
@Component
public class TutorEventPublisher {

    private static final Logger log = LoggerFactory.getLogger(TutorEventPublisher.class);

    private final ApplicationEventPublisher publisher;

    public TutorEventPublisher(ApplicationEventPublisher publisher) {
        this.publisher = publisher;
    }

    public void publishCreated(TutorSessionCreatedEvent event) {
        log.debug("Tutor session created: tutorSessionId={}, studentId={}",
                event.tutorSessionId(), event.studentId());
        publisher.publishEvent(event);
    }

    public void publishStarted(TutorSessionStartedEvent event) {
        log.debug("Tutor session started: tutorSessionId={}, studentId={}",
                event.tutorSessionId(), event.studentId());
        publisher.publishEvent(event);
    }

    public void publishPaused(TutorSessionPausedEvent event) {
        log.debug("Tutor session paused: tutorSessionId={}, currentStep={}",
                event.tutorSessionId(), event.currentStep());
        publisher.publishEvent(event);
    }

    public void publishResumed(TutorSessionResumedEvent event) {
        log.debug("Tutor session resumed: tutorSessionId={}, currentStep={}",
                event.tutorSessionId(), event.currentStep());
        publisher.publishEvent(event);
    }

    public void publishCompleted(TutorSessionCompletedEvent event) {
        log.debug("Tutor session completed: tutorSessionId={}, completionPercentage={}",
                event.tutorSessionId(), event.completionPercentage());
        publisher.publishEvent(event);
    }

    public void publishCancelled(TutorSessionCancelledEvent event) {
        log.debug("Tutor session cancelled: tutorSessionId={}, currentStep={}",
                event.tutorSessionId(), event.currentStep());
        publisher.publishEvent(event);
    }

    public void publishResponseGenerated(TutorResponseGeneratedEvent event) {
        log.debug("Tutor response generated: tutorSessionId={}, stepNumber={}, checkpoint={}",
                event.tutorSessionId(), event.stepNumber(), event.checkpoint());
        publisher.publishEvent(event);
    }
}
