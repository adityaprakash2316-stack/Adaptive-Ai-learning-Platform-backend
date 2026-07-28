package com.smart.tutor.data.lineage;

import java.util.Set;

public record FeatureLineage(
        String featureName,
        Set<String> sourceFields) {

    public FeatureLineage {
        sourceFields = sourceFields == null ? Set.of() : Set.copyOf(sourceFields);
    }
}
