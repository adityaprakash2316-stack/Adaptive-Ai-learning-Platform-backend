package com.smart.tutor.data.registry;

import com.smart.tutor.data.configuration.RegistryProperties;
import com.smart.tutor.data.exception.RegistryException;
import com.smart.tutor.service.behavior.DatasetMetadata;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class DatasetRegistry {

    private final Map<String, DatasetMetadata> datasets = new ConcurrentHashMap<>();
    private final RegistryProperties registryProperties;

    public DatasetRegistry(RegistryProperties registryProperties) {
        this.registryProperties = registryProperties;
    }

    public void register(String datasetId, DatasetMetadata datasetMetadata) {
        if (!datasets.containsKey(datasetId) && datasets.size() >= registryProperties.getMaxDatasets()) {
            throw new RegistryException("Dataset registry capacity exceeded");
        }
        datasets.put(datasetId, datasetMetadata);
    }

    public Optional<DatasetMetadata> find(String datasetId) {
        return Optional.ofNullable(datasets.get(datasetId));
    }

    public List<String> datasetIds() {
        return List.copyOf(datasets.keySet());
    }

    public List<DatasetMetadata> findAll() {
        return List.copyOf(datasets.values());
    }

    public int size() {
        return datasets.size();
    }
}
