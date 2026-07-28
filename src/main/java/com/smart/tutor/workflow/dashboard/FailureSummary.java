package com.smart.tutor.workflow.dashboard;

import java.util.Map;

public record FailureSummary(
        long totalFailures,
        Map<String, Long> failuresByCategory) {
}
