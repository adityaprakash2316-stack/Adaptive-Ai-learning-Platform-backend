package com.smart.tutor.data.lineage;

import java.util.Set;

public record DatasetLineage(
        String datasetId,
        String sourceDescription,
        Set<String> derivedFeatureNames) {

    public DatasetLineage {
        derivedFeatureNames = derivedFeatureNames == null ? Set.of() : Set.copyOf(derivedFeatureNames);
    }
}
