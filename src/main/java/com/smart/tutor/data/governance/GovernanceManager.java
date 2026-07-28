package com.smart.tutor.data.governance;

import com.smart.tutor.data.configuration.GovernanceProperties;
import com.smart.tutor.data.events.DataGovernanceEventPublisher;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.concurrent.atomic.AtomicReference;

@Component
public class GovernanceManager {

    private final AtomicReference<GovernancePolicy> activePolicy;
    private final DataGovernanceEventPublisher dataGovernanceEventPublisher;

    public GovernanceManager(GovernanceProperties governanceProperties, DataGovernanceEventPublisher dataGovernanceEventPublisher) {
        this.activePolicy = new AtomicReference<>(new GovernancePolicy(
                "default-policy",
                governanceProperties.getMinimumQualityScore(),
                governanceProperties.isApprovalRequired(),
                Instant.now()));
        this.dataGovernanceEventPublisher = dataGovernanceEventPublisher;
    }

    public GovernancePolicy currentPolicy() {
        return activePolicy.get();
    }

    public void updatePolicy(GovernancePolicy governancePolicy) {
        activePolicy.set(governancePolicy);
        dataGovernanceEventPublisher.governancePolicyUpdated(this, governancePolicy.policyName());
    }
}
