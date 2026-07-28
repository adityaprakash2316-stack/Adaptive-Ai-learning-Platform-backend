package com.smart.tutor.data.feature_metadata;

import com.smart.tutor.data.events.DataGovernanceEventPublisher;
import com.smart.tutor.data.exception.FeatureMetadataException;
import com.smart.tutor.data.registry.FeatureRegistry;
import com.smart.tutor.service.feature.FeatureSchema;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.List;
import java.util.Set;

@Component
public class FeatureMetadataService {

    private final FeatureRegistry featureRegistry;
    private final FeatureMetadataValidator featureMetadataValidator;
    private final DataGovernanceEventPublisher dataGovernanceEventPublisher;

    public FeatureMetadataService(FeatureRegistry featureRegistry,
                                   FeatureMetadataValidator featureMetadataValidator,
                                   DataGovernanceEventPublisher dataGovernanceEventPublisher) {
        this.featureRegistry = featureRegistry;
        this.featureMetadataValidator = featureMetadataValidator;
        this.dataGovernanceEventPublisher = dataGovernanceEventPublisher;
    }

    @PostConstruct
    public void loadFromFeatureSchema() {
        FeatureVersion featureVersion = new FeatureVersion(FeatureSchema.SCHEMA_VERSION, FeatureSchema.SCHEMA_VERSION, false);
        for (FeatureSchema.FeatureDefinition definition : FeatureSchema.definitions()) {
            FeatureDescriptor descriptor = new FeatureDescriptor(definition, FeatureCategory.DERIVED, Set.of());
            FeatureMetadata featureMetadata = new FeatureMetadata(definition.name(), descriptor, featureVersion, Instant.now());
            registerInternal(featureMetadata);
        }
    }

    public FeatureMetadata registerFeature(FeatureMetadata featureMetadata) {
        featureMetadataValidator.validate(featureMetadata);
        registerInternal(featureMetadata);
        return featureMetadata;
    }

    private void registerInternal(FeatureMetadata featureMetadata) {
        featureRegistry.register(featureMetadata);
        dataGovernanceEventPublisher.featureRegistered(this, featureMetadata.featureName());
    }

    public FeatureMetadata requireFeature(String featureName) {
        return featureRegistry.find(featureName)
                .orElseThrow(() -> new FeatureMetadataException("Feature not registered: " + featureName));
    }

    public List<FeatureMetadata> listFeatures() {
        return featureRegistry.findAll();
    }
}
