package com.smart.tutor.data.events;

public class DatasetApprovedEvent extends DataGovernanceEvent {

    private final String datasetId;
    private final String approvedBy;

    public DatasetApprovedEvent(Object source, String datasetId, String approvedBy) {
        super(source);
        this.datasetId = datasetId;
        this.approvedBy = approvedBy;
    }

    public String getDatasetId() {
        return datasetId;
    }

    public String getApprovedBy() {
        return approvedBy;
    }
}
