package com.smart.tutor.workflow.events;

import com.smart.tutor.workflow.lifecycle.JobLifecycleState;

public class WorkflowLifecycleEvent extends WorkflowEvent {

    private final String subjectId;
    private final JobLifecycleState state;

    public WorkflowLifecycleEvent(Object source, String subjectId, JobLifecycleState state) {
        super(source);
        this.subjectId = subjectId;
        this.state = state;
    }

    public String getSubjectId() {
        return subjectId;
    }

    public JobLifecycleState getState() {
        return state;
    }
}
