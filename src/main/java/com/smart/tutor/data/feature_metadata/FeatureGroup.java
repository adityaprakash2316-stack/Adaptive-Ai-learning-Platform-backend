package com.smart.tutor.data.feature_metadata;

import java.util.Set;

public record FeatureGroup(
        String groupName,
        Set<String> featureNames) {

    public FeatureGroup {
        featureNames = featureNames == null ? Set.of() : Set.copyOf(featureNames);
    }
}
