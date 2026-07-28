package com.smart.tutor.event;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;

/**
 * Chapter 9C's counterpart to ReasoningEventPublisher -- kept as its
 * own component (rather than folding Learning Diagnosis events into an
 * existing publisher) so this chapter's dependents (LearningDiagnosisService)
 * only need to know about Learning-Diagnosis-domain events, and so no
 * existing publisher's surface has to change.
 */
@Component
public class LearningDiagnosisEventPublisher {

    private final ApplicationEventPublisher delegate;

    public LearningDiagnosisEventPublisher(ApplicationEventPublisher delegate) {
        this.delegate = delegate;
    }

    public void publishLearningDiagnosisStarted(LearningDiagnosisStartedEvent event) {
        delegate.publishEvent(event);
    }

    public void publishLearningDiagnosisCompleted(LearningDiagnosisCompletedEvent event) {
        delegate.publishEvent(event);
    }

    public void publishLearningDiagnosisStored(LearningDiagnosisStoredEvent event) {
        delegate.publishEvent(event);
    }

    public void publishLearningDiagnosisAudited(LearningDiagnosisAuditedEvent event) {
        delegate.publishEvent(event);
    }

    public void publishLearningDiagnosisFailed(LearningDiagnosisFailedEvent event) {
        delegate.publishEvent(event);
    }
}
