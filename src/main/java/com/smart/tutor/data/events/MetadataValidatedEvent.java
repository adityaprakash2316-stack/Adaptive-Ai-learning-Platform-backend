package com.smart.tutor.data.events;

public class MetadataValidatedEvent extends DataGovernanceEvent {

    private final String subjectId;
    private final boolean valid;

    public MetadataValidatedEvent(Object source, String subjectId, boolean valid) {
        super(source);
        this.subjectId = subjectId;
        this.valid = valid;
    }

    public String getSubjectId() {
        return subjectId;
    }

    public boolean isValid() {
        return valid;
    }
}
