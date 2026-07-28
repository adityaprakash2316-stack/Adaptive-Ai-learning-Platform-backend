package com.smart.tutor.data.analytics;

import java.time.Instant;

public record UsageStatistics(
        long totalDatasetLookups,
        long totalFeatureLookups,
        Instant capturedAt) {
}
