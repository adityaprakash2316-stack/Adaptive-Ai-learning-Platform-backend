package com.smart.tutor.data.registry;

import com.smart.tutor.data.configuration.RegistryProperties;
import com.smart.tutor.data.exception.RegistryException;
import com.smart.tutor.data.feature_metadata.FeatureMetadata;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class FeatureRegistry {

    private final Map<String, FeatureMetadata> features = new ConcurrentHashMap<>();
    private final RegistryProperties registryProperties;

    public FeatureRegistry(RegistryProperties registryProperties) {
        this.registryProperties = registryProperties;
    }

    public void register(FeatureMetadata featureMetadata) {
        if (!features.containsKey(featureMetadata.featureName()) && features.size() >= registryProperties.getMaxFeatures()) {
            throw new RegistryException("Feature registry capacity exceeded");
        }
        features.put(featureMetadata.featureName(), featureMetadata);
    }

    public Optional<FeatureMetadata> find(String featureName) {
        return Optional.ofNullable(features.get(featureName));
    }

    public List<FeatureMetadata> findAll() {
        return List.copyOf(features.values());
    }

    public int size() {
        return features.size();
    }
}
