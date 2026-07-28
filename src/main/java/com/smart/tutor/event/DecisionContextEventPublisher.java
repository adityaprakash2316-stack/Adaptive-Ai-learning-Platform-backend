package com.smart.tutor.event;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;

/**
 * Chapter 9A's counterpart to BehaviorEventPublisher -- kept as its own
 * component (rather than folding Decision Context events into an
 * existing publisher) so this chapter's dependents (DecisionContextService)
 * only need to know about Decision Context-domain events, and so no
 * existing publisher's surface has to change.
 */
@Component
public class DecisionContextEventPublisher {

    private final ApplicationEventPublisher delegate;

    public DecisionContextEventPublisher(ApplicationEventPublisher delegate) {
        this.delegate = delegate;
    }

    public void publishDecisionContextCreated(DecisionContextCreatedEvent event) {
        delegate.publishEvent(event);
    }

    public void publishDecisionContextValidated(DecisionContextValidatedEvent event) {
        delegate.publishEvent(event);
    }

    public void publishDecisionPolicyEvaluated(DecisionPolicyEvaluatedEvent event) {
        delegate.publishEvent(event);
    }

    public void publishDecisionRuleEvaluated(DecisionRuleEvaluatedEvent event) {
        delegate.publishEvent(event);
    }

    public void publishDecisionContextCached(DecisionContextCachedEvent event) {
        delegate.publishEvent(event);
    }
}
