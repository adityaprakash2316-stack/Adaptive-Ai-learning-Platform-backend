package com.smart.tutor.data.governance;

import java.time.Instant;

public record GovernancePolicy(
        String policyName,
        double minimumQualityScore,
        boolean approvalRequired,
        Instant effectiveFrom) {
}
