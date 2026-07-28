package com.smart.tutor.data.catalog;

import com.smart.tutor.service.behavior.DatasetMetadata;

public final class DatasetIdentifiers {

    private DatasetIdentifiers() {
    }

    public static String idFor(DatasetMetadata metadata) {
        String studentPart = metadata.studentId() == null ? "ALL" : String.valueOf(metadata.studentId());
        return metadata.scope() + ":" + studentPart + ":" + metadata.version().label();
    }

    public static DatasetCatalogDTO toDto(DatasetMetadata metadata) {
        return new DatasetCatalogDTO(
                idFor(metadata),
                metadata.scope(),
                metadata.studentId(),
                metadata.version().label(),
                metadata.schemaVersion(),
                metadata.recordCount(),
                metadata.featureCount(),
                metadata.qualityScore(),
                metadata.createdAt());
    }
}
