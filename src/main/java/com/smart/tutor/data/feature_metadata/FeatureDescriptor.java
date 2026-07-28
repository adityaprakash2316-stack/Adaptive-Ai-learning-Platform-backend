package com.smart.tutor.data.feature_metadata;

import com.smart.tutor.service.feature.FeatureSchema;

import java.util.Set;

public record FeatureDescriptor(
        FeatureSchema.FeatureDefinition definition,
        FeatureCategory category,
        Set<FeatureTag> tags) {

    public FeatureDescriptor {
        tags = tags == null ? Set.of() : Set.copyOf(tags);
    }
}
