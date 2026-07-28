package com.smart.tutor.data.feature_metadata;

import java.time.Instant;

public record FeatureMetadata(
        String featureName,
        FeatureDescriptor descriptor,
        FeatureVersion version,
        Instant registeredAt) {
}
