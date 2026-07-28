package com.smart.tutor.event;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;
/**
 * Chapter 9D's counterpart to LearningDiagnosisEventPublisher -- kept as
 * its own component (rather than folding Strategy Selection events into
 * an existing publisher) so this chapter's dependents
 * (StrategySelectionService) only need to know about
 * Strategy-Selection-domain events, and so no existing publisher's
 * surface has to change.
 */
@Component
public class StrategyEventPublisher {
    private final ApplicationEventPublisher delegate;
    public StrategyEventPublisher(ApplicationEventPublisher delegate) {
        this.delegate = delegate;
    }
    public void publishStrategySelectionStarted(StrategySelectionStartedEvent event) {
        delegate.publishEvent(event);
    }
    public void publishStrategySelected(StrategySelectedEvent event) {
        delegate.publishEvent(event);
    }
    public void publishStrategyStored(StrategyStoredEvent event) {
        delegate.publishEvent(event);
    }
    public void publishStrategyAudited(StrategyAuditedEvent event) {
        delegate.publishEvent(event);
    }
    public void publishStrategySelectionFailed(StrategySelectionFailedEvent event) {
        delegate.publishEvent(event);
    }
}
