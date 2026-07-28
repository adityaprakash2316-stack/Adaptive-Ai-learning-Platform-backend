package com.smart.tutor.data.catalog;

import com.smart.tutor.data.registry.DatasetRegistry;
import com.smart.tutor.service.behavior.DatasetMetadata;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class DatasetCatalog {

    private final DatasetRegistry datasetRegistry;

    public DatasetCatalog(DatasetRegistry datasetRegistry) {
        this.datasetRegistry = datasetRegistry;
    }

    public List<DatasetCatalogDTO> listAll() {
        return datasetRegistry.findAll().stream().map(DatasetIdentifiers::toDto).toList();
    }

    public DatasetSummary summarize() {
        List<DatasetMetadata> all = datasetRegistry.findAll();
        double averageQuality = all.stream().mapToDouble(DatasetMetadata::qualityScore).average().orElse(0.0);
        int totalRecords = all.stream().mapToInt(DatasetMetadata::recordCount).sum();
        return new DatasetSummary(all.size(), averageQuality, totalRecords);
    }
}
