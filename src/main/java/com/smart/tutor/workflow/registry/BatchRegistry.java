package com.smart.tutor.workflow.registry;

import com.smart.tutor.workflow.metadata.BatchMetadata;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class BatchRegistry {

    private final Map<String, BatchMetadata> batches = new ConcurrentHashMap<>();

    public void register(BatchMetadata batchMetadata) {
        batches.put(batchMetadata.batchId(), batchMetadata);
    }

    public Optional<BatchMetadata> find(String batchId) {
        return Optional.ofNullable(batches.get(batchId));
    }

    public List<BatchMetadata> findAll() {
        return List.copyOf(batches.values());
    }
}
