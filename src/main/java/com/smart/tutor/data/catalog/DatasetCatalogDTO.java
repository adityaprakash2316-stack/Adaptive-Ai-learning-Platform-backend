package com.smart.tutor.data.catalog;

import java.time.LocalDateTime;

public record DatasetCatalogDTO(
        String datasetId,
        String scope,
        Long studentId,
        String versionLabel,
        String schemaVersion,
        int recordCount,
        int featureCount,
        double qualityScore,
        LocalDateTime createdAt) {
}
