package com.smart.tutor.data.registry;

import org.springframework.stereotype.Component;

@Component
public class MetadataRegistry {

    private final DatasetRegistry datasetRegistry;
    private final FeatureRegistry featureRegistry;

    public MetadataRegistry(DatasetRegistry datasetRegistry, FeatureRegistry featureRegistry) {
        this.datasetRegistry = datasetRegistry;
        this.featureRegistry = featureRegistry;
    }

    public int totalDatasets() {
        return datasetRegistry.size();
    }

    public int totalFeatures() {
        return featureRegistry.size();
    }
}
