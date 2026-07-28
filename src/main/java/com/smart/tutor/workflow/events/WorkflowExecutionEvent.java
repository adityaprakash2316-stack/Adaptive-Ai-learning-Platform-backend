package com.smart.tutor.workflow.events;

public class WorkflowExecutionEvent extends WorkflowEvent {

    private final String workflowId;
    private final boolean success;
    private final long durationMs;

    public WorkflowExecutionEvent(Object source, String workflowId, boolean success, long durationMs) {
        super(source);
        this.workflowId = workflowId;
        this.success = success;
        this.durationMs = durationMs;
    }

    public String getWorkflowId() {
        return workflowId;
    }

    public boolean isSuccess() {
        return success;
    }

    public long getDurationMs() {
        return durationMs;
    }
}
