package com.smart.tutor.data.events;

public class LineageUpdatedEvent extends DataGovernanceEvent {

    private final String subjectId;

    public LineageUpdatedEvent(Object source, String subjectId) {
        super(source);
        this.subjectId = subjectId;
    }

    public String getSubjectId() {
        return subjectId;
    }
}
