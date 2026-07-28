package com.smart.tutor.event;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;

/**
 * Thin wrapper around Spring's ApplicationEventPublisher. Exists as its own
 * component (rather than injecting ApplicationEventPublisher directly into
 * TutoringService) so:
 *  - TutoringService's dependency list reads as domain concepts, not
 *    framework plumbing
 *  - the publishing call sites can be unit-tested by mocking one small
 *    interface-shaped class instead of a Spring framework type
 *  - if this ever needs to become async / cross-process (Kafka, etc. --
 *    see roadmap Phase 14), only this class changes
 */
@Component
public class TutoringEventPublisher {

    private final ApplicationEventPublisher delegate;

    public TutoringEventPublisher(ApplicationEventPublisher delegate) {
        this.delegate = delegate;
    }

    public void publishTurnCompleted(TurnCompletedEvent event) {
        delegate.publishEvent(event);
    }

    public void publishMasteryAchieved(MasteryAchievedEvent event) {
        delegate.publishEvent(event);
    }

    public void publishQuizCompleted(QuizCompletedEvent event) {
        delegate.publishEvent(event);
    }

    public void publishLearningPathChanged(LearningPathChangedEvent event) {
        delegate.publishEvent(event);
    }

    public void publishReportGenerated(ReportGeneratedEvent event) {
        delegate.publishEvent(event);
    }
}
