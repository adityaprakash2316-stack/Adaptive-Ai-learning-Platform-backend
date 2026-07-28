package com.smart.tutor.data.events;

public class GovernancePolicyUpdatedEvent extends DataGovernanceEvent {

    private final String policyName;

    public GovernancePolicyUpdatedEvent(Object source, String policyName) {
        super(source);
        this.policyName = policyName;
    }

    public String getPolicyName() {
        return policyName;
    }
}
