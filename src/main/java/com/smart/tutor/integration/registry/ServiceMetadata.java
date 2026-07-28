package com.smart.tutor.integration.registry;

import java.time.Instant;
import java.util.Set;

public record ServiceMetadata(
        String serviceId,
        String displayName,
        String baseUrl,
        boolean healthy,
        Set<String> tags,
        Instant registeredAt) {

    public ServiceMetadata {
        tags = tags == null ? Set.of() : Set.copyOf(tags);
    }

    public ServiceMetadata withHealthy(boolean isHealthy) {
        return new ServiceMetadata(serviceId, displayName, baseUrl, isHealthy, tags, registeredAt);
    }
}
