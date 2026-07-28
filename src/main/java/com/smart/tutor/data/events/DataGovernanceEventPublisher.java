package com.smart.tutor.data.events;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;

@Component
public class DataGovernanceEventPublisher {

    private final ApplicationEventPublisher applicationEventPublisher;

    public DataGovernanceEventPublisher(ApplicationEventPublisher applicationEventPublisher) {
        this.applicationEventPublisher = applicationEventPublisher;
    }

    public void datasetRegistered(Object source, String datasetId) {
        applicationEventPublisher.publishEvent(new DatasetRegisteredEvent(source, datasetId));
    }

    public void datasetApproved(Object source, String datasetId, String approvedBy) {
        applicationEventPublisher.publishEvent(new DatasetApprovedEvent(source, datasetId, approvedBy));
    }

    public void featureRegistered(Object source, String featureName) {
        applicationEventPublisher.publishEvent(new FeatureRegisteredEvent(source, featureName));
    }

    public void featureUpdated(Object source, String featureName) {
        applicationEventPublisher.publishEvent(new FeatureUpdatedEvent(source, featureName));
    }

    public void metadataValidated(Object source, String subjectId, boolean valid) {
        applicationEventPublisher.publishEvent(new MetadataValidatedEvent(source, subjectId, valid));
    }

    public void governancePolicyUpdated(Object source, String policyName) {
        applicationEventPublisher.publishEvent(new GovernancePolicyUpdatedEvent(source, policyName));
    }

    public void lineageUpdated(Object source, String subjectId) {
        applicationEventPublisher.publishEvent(new LineageUpdatedEvent(source, subjectId));
    }

    public void registrySynchronized(Object source, int totalDatasets, int totalFeatures) {
        applicationEventPublisher.publishEvent(new RegistrySynchronizedEvent(source, totalDatasets, totalFeatures));
    }
}
