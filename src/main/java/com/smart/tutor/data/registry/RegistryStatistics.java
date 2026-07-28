package com.smart.tutor.data.registry;

import java.time.Instant;

public record RegistryStatistics(
        int totalDatasets,
        int totalFeatures,
        Instant capturedAt) {
}
