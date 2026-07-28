package com.smart.tutor.data.dashboard;

import com.smart.tutor.data.feature_metadata.FeatureCategory;
import com.smart.tutor.data.feature_metadata.FeatureMetadata;

import java.time.Instant;
import java.util.List;
import java.util.Map;

public record FeatureDashboardDTO(
        List<FeatureMetadata> features,
        Map<FeatureCategory, Long> countByCategory,
        Instant generatedAt) {
}
