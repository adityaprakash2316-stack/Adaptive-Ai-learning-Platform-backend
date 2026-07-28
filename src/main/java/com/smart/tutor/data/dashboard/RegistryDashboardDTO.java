package com.smart.tutor.data.dashboard;

import com.smart.tutor.data.registry.RegistryStatistics;

import java.time.Instant;

public record RegistryDashboardDTO(
        RegistryStatistics registryStatistics,
        Instant generatedAt) {
}
