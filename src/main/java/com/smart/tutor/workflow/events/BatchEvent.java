package com.smart.tutor.workflow.events;

public class BatchEvent extends WorkflowEvent {

    private final String batchId;
    private final String status;

    public BatchEvent(Object source, String batchId, String status) {
        super(source);
        this.batchId = batchId;
        this.status = status;
    }

    public String getBatchId() {
        return batchId;
    }

    public String getStatus() {
        return status;
    }
}
