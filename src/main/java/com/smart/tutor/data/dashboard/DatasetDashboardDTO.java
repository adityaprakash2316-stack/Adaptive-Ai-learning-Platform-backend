package com.smart.tutor.data.dashboard;

import com.smart.tutor.data.catalog.DatasetCatalogDTO;
import com.smart.tutor.data.catalog.DatasetSummary;

import java.time.Instant;
import java.util.List;

public record DatasetDashboardDTO(
        List<DatasetCatalogDTO> datasets,
        DatasetSummary summary,
        Instant generatedAt) {
}
