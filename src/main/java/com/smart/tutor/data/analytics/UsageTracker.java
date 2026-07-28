package com.smart.tutor.data.analytics;

import org.springframework.stereotype.Component;

import java.util.concurrent.atomic.AtomicLong;

@Component
public class UsageTracker {

    private final AtomicLong datasetLookups = new AtomicLong();
    private final AtomicLong featureLookups = new AtomicLong();

    public void recordDatasetLookup() {
        datasetLookups.incrementAndGet();
    }

    public void recordFeatureLookup() {
        featureLookups.incrementAndGet();
    }

    public UsageStatistics snapshot() {
        return new UsageStatistics(datasetLookups.get(), featureLookups.get(), java.time.Instant.now());
    }
}
