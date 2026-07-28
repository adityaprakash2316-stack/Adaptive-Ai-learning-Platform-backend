package com.smart.tutor.workflow.events;

public class TaskEvent extends WorkflowEvent {

    private final String taskId;
    private final String status;

    public TaskEvent(Object source, String taskId, String status) {
        super(source);
        this.taskId = taskId;
        this.status = status;
    }

    public String getTaskId() {
        return taskId;
    }

    public String getStatus() {
        return status;
    }
}
