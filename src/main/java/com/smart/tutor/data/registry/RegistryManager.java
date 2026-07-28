package com.smart.tutor.data.registry;

import org.springframework.stereotype.Component;

import java.time.Instant;

@Component
public class RegistryManager {

    private final MetadataRegistry metadataRegistry;

    public RegistryManager(MetadataRegistry metadataRegistry) {
        this.metadataRegistry = metadataRegistry;
    }

    public RegistryStatistics statistics() {
        return new RegistryStatistics(metadataRegistry.totalDatasets(), metadataRegistry.totalFeatures(), Instant.now());
    }
}
