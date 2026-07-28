package com.smart.tutor.data.events;

public class FeatureUpdatedEvent extends DataGovernanceEvent {

    private final String featureName;

    public FeatureUpdatedEvent(Object source, String featureName) {
        super(source);
        this.featureName = featureName;
    }

    public String getFeatureName() {
        return featureName;
    }
}
