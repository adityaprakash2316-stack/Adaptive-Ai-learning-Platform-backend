package com.smart.tutor.data.analytics;

import com.smart.tutor.data.catalog.DatasetSummary;
import com.smart.tutor.data.catalog.DatasetCatalog;
import org.springframework.stereotype.Component;

@Component
public class DatasetAnalyticsService {

    private final DatasetCatalog datasetCatalog;
    private final UsageTracker usageTracker;

    public DatasetAnalyticsService(DatasetCatalog datasetCatalog, UsageTracker usageTracker) {
        this.datasetCatalog = datasetCatalog;
        this.usageTracker = usageTracker;
    }

    public DatasetSummary summarize() {
        usageTracker.recordDatasetLookup();
        return datasetCatalog.summarize();
    }
}
