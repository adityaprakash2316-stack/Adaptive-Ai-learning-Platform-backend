package com.smart.tutor.data.events;

public class RegistrySynchronizedEvent extends DataGovernanceEvent {

    private final int totalDatasets;
    private final int totalFeatures;

    public RegistrySynchronizedEvent(Object source, int totalDatasets, int totalFeatures) {
        super(source);
        this.totalDatasets = totalDatasets;
        this.totalFeatures = totalFeatures;
    }

    public int getTotalDatasets() {
        return totalDatasets;
    }

    public int getTotalFeatures() {
        return totalFeatures;
    }
}
