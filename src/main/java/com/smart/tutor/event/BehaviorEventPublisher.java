package com.smart.tutor.event;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;

/**
 * Phase 2 counterpart to TutoringEventPublisher -- kept as a separate
 * component (rather than folding behavior events into the Phase 1
 * publisher) so Phase 1's event surface stays untouched and this class's
 * dependents (BehaviorService, BehaviorLogger, StudentLearningProfileService)
 * only need to know about behavior-domain events.
 */
@Component
public class BehaviorEventPublisher {

    private final ApplicationEventPublisher delegate;

    public BehaviorEventPublisher(ApplicationEventPublisher delegate) {
        this.delegate = delegate;
    }

    public void publishBehaviorLogged(BehaviorLoggedEvent event) {
        delegate.publishEvent(event);
    }

    public void publishBehaviorPredicted(BehaviorPredictedEvent event) {
        delegate.publishEvent(event);
    }

    public void publishLearningProfileUpdated(LearningProfileUpdatedEvent event) {
        delegate.publishEvent(event);
    }

    public void publishFeatureExtracted(FeatureExtractedEvent event) {
        delegate.publishEvent(event);
    }

    public void publishFeatureStoreUpdated(FeatureStoreUpdatedEvent event) {
        delegate.publishEvent(event);
    }

    public void publishDatasetExported(DatasetExportedEvent event) {
        delegate.publishEvent(event);
    }

    public void publishDatasetValidated(DatasetValidatedEvent event) {
        delegate.publishEvent(event);
    }

    public void publishLearningMetricUpdated(LearningMetricUpdatedEvent event) {
        delegate.publishEvent(event);
    }
}
