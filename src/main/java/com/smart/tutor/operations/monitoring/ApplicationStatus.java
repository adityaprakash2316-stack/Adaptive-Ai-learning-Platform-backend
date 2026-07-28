package com.smart.tutor.operations.monitoring;

import java.time.Instant;

public record ApplicationStatus(
        String processName,
        Instant startedAt,
        long uptimeMillis) {
}
