package com.smart.tutor.data.events;

public class FeatureRegisteredEvent extends DataGovernanceEvent {

    private final String featureName;

    public FeatureRegisteredEvent(Object source, String featureName) {
        super(source);
        this.featureName = featureName;
    }

    public String getFeatureName() {
        return featureName;
    }
}
