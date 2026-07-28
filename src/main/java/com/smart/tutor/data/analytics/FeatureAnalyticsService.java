package com.smart.tutor.data.analytics;

import com.smart.tutor.data.feature_metadata.FeatureCategory;
import com.smart.tutor.data.feature_metadata.FeatureMetadataService;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.stream.Collectors;

@Component
public class FeatureAnalyticsService {

    private final FeatureMetadataService featureMetadataService;
    private final UsageTracker usageTracker;

    public FeatureAnalyticsService(FeatureMetadataService featureMetadataService, UsageTracker usageTracker) {
        this.featureMetadataService = featureMetadataService;
        this.usageTracker = usageTracker;
    }

    public Map<FeatureCategory, Long> countByCategory() {
        usageTracker.recordFeatureLookup();
        return featureMetadataService.listFeatures().stream()
                .collect(Collectors.groupingBy(feature -> feature.descriptor().category(), Collectors.counting()));
    }
}
