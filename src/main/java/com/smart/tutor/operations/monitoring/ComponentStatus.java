package com.smart.tutor.operations.monitoring;

import java.time.Instant;

public record ComponentStatus(
        String componentName,
        String status,
        Instant reportedAt) {
}
