package com.smart.tutor.data.feature_metadata;

import com.smart.tutor.data.exception.FeatureMetadataException;
import com.smart.tutor.service.feature.FeatureSchema;
import org.springframework.stereotype.Component;

@Component
public class FeatureMetadataValidator {

    public void validate(FeatureMetadata featureMetadata) {
        if (featureMetadata.featureName() == null || featureMetadata.featureName().isBlank()) {
            throw new FeatureMetadataException("Feature name must not be blank");
        }
        if (!FeatureSchema.isKnownKey(featureMetadata.featureName())) {
            throw new FeatureMetadataException("Feature is not part of the known feature schema: " + featureMetadata.featureName());
        }
    }
}
