package com.smart.tutor.data.lineage;

import java.util.Set;

public record PipelineLineage(
        String pipelineId,
        Set<String> consumesDatasetIds,
        Set<String> producesFeatureNames) {

    public PipelineLineage {
        consumesDatasetIds = consumesDatasetIds == null ? Set.of() : Set.copyOf(consumesDatasetIds);
        producesFeatureNames = producesFeatureNames == null ? Set.of() : Set.copyOf(producesFeatureNames);
    }
}
