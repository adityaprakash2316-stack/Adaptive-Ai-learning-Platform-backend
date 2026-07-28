package com.smart.tutor.operations.reporting;

import com.smart.tutor.operations.monitoring.ApplicationStatus;
import com.smart.tutor.operations.monitoring.ResourceStatus;

import java.time.Instant;

public record SystemStatusReport(
        ApplicationStatus applicationStatus,
        ResourceStatus resourceStatus,
        String overallHealthStatus,
        Instant generatedAt) {
}
