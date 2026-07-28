package com.smart.tutor.workflow.events;

public class SchedulerEvent extends WorkflowEvent {

    private final String scheduleId;
    private final String action;

    public SchedulerEvent(Object source, String scheduleId, String action) {
        super(source);
        this.scheduleId = scheduleId;
        this.action = action;
    }

    public String getScheduleId() {
        return scheduleId;
    }

    public String getAction() {
        return action;
    }
}
