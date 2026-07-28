package com.smart.tutor.data.catalog;

import com.smart.tutor.data.registry.DatasetRegistry;
import com.smart.tutor.service.behavior.DatasetMetadata;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class DatasetSearch {

    private final DatasetRegistry datasetRegistry;

    public DatasetSearch(DatasetRegistry datasetRegistry) {
        this.datasetRegistry = datasetRegistry;
    }

    public List<DatasetMetadata> byScope(String scope) {
        return datasetRegistry.findAll().stream()
                .filter(metadata -> metadata.scope().equalsIgnoreCase(scope))
                .toList();
    }

    public List<DatasetMetadata> byMinimumQuality(double minimumQuality) {
        return datasetRegistry.findAll().stream()
                .filter(metadata -> metadata.qualityScore() >= minimumQuality)
                .toList();
    }
}
