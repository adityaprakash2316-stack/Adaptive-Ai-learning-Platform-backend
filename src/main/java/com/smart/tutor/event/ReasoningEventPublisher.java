package com.smart.tutor.event;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;

/**
 * Chapter 9B's counterpart to DecisionContextEventPublisher -- kept as
 * its own component (rather than folding Reasoning events into an
 * existing publisher) so this chapter's dependents (ReasoningService)
 * only need to know about Reasoning-domain events, and so no existing
 * publisher's surface has to change.
 */
@Component
public class ReasoningEventPublisher {

    private final ApplicationEventPublisher delegate;

    public ReasoningEventPublisher(ApplicationEventPublisher delegate) {
        this.delegate = delegate;
    }

    public void publishReasoningStarted(ReasoningStartedEvent event) {
        delegate.publishEvent(event);
    }

    public void publishReasoningCompleted(ReasoningCompletedEvent event) {
        delegate.publishEvent(event);
    }

    public void publishReasoningStored(ReasoningStoredEvent event) {
        delegate.publishEvent(event);
    }

    public void publishReasoningAudited(ReasoningAuditedEvent event) {
        delegate.publishEvent(event);
    }

    public void publishReasoningFailed(ReasoningFailedEvent event) {
        delegate.publishEvent(event);
    }
}
