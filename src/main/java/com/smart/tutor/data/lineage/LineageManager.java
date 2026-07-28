package com.smart.tutor.data.lineage;

import com.smart.tutor.data.events.DataGovernanceEventPublisher;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class LineageManager {

    private final Map<String, DatasetLineage> datasetLineages = new ConcurrentHashMap<>();
    private final Map<String, FeatureLineage> featureLineages = new ConcurrentHashMap<>();
    private final Map<String, PipelineLineage> pipelineLineages = new ConcurrentHashMap<>();
    private final DependencyGraph dependencyGraph;
    private final DataGovernanceEventPublisher dataGovernanceEventPublisher;

    public LineageManager(DependencyGraph dependencyGraph, DataGovernanceEventPublisher dataGovernanceEventPublisher) {
        this.dependencyGraph = dependencyGraph;
        this.dataGovernanceEventPublisher = dataGovernanceEventPublisher;
    }

    public void recordDatasetLineage(DatasetLineage datasetLineage) {
        datasetLineages.put(datasetLineage.datasetId(), datasetLineage);
        datasetLineage.derivedFeatureNames().forEach(featureName -> dependencyGraph.addDependency(datasetLineage.datasetId(), featureName));
        dataGovernanceEventPublisher.lineageUpdated(this, datasetLineage.datasetId());
    }

    public void recordFeatureLineage(FeatureLineage featureLineage) {
        featureLineages.put(featureLineage.featureName(), featureLineage);
        dataGovernanceEventPublisher.lineageUpdated(this, featureLineage.featureName());
    }

    public void recordPipelineLineage(PipelineLineage pipelineLineage) {
        pipelineLineages.put(pipelineLineage.pipelineId(), pipelineLineage);
        pipelineLineage.consumesDatasetIds().forEach(datasetId -> dependencyGraph.addDependency(pipelineLineage.pipelineId(), datasetId));
        dataGovernanceEventPublisher.lineageUpdated(this, pipelineLineage.pipelineId());
    }

    public Optional<DatasetLineage> datasetLineage(String datasetId) {
        return Optional.ofNullable(datasetLineages.get(datasetId));
    }

    public Optional<FeatureLineage> featureLineage(String featureName) {
        return Optional.ofNullable(featureLineages.get(featureName));
    }

    public Optional<PipelineLineage> pipelineLineage(String pipelineId) {
        return Optional.ofNullable(pipelineLineages.get(pipelineId));
    }
}
