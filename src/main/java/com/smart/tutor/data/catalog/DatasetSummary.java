package com.smart.tutor.data.catalog;

public record DatasetSummary(
        int totalDatasets,
        double averageQualityScore,
        int totalRecords) {
}
