package com.smart.tutor.workflow.dashboard;

import java.time.Instant;
import java.util.Set;

public record TaskDashboardResponse(
        Set<String> registeredTaskNames,
        Instant generatedAt) {
}
