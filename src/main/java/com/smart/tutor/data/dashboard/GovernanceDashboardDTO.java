package com.smart.tutor.data.dashboard;

import com.smart.tutor.data.governance.GovernancePolicy;

import java.time.Instant;

public record GovernanceDashboardDTO(
        GovernancePolicy activePolicy,
        double complianceRate,
        Instant generatedAt) {
}
