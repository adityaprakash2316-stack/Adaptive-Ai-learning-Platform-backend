package com.smart.tutor.data.events;

public class DatasetRegisteredEvent extends DataGovernanceEvent {

    private final String datasetId;

    public DatasetRegisteredEvent(Object source, String datasetId) {
        super(source);
        this.datasetId = datasetId;
    }

    public String getDatasetId() {
        return datasetId;
    }
}
