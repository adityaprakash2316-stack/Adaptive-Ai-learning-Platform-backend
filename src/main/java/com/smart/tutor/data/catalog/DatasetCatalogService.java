package com.smart.tutor.data.catalog;

import com.smart.tutor.data.configuration.DatasetProperties;
import com.smart.tutor.data.events.DataGovernanceEventPublisher;
import com.smart.tutor.data.registry.DatasetRegistry;
import com.smart.tutor.event.DatasetExportedEvent;
import com.smart.tutor.service.behavior.DatasetExportService;
import com.smart.tutor.service.behavior.DatasetMetadata;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
public class DatasetCatalogService {

    private final DatasetExportService datasetExportService;
    private final DatasetRegistry datasetRegistry;
    private final DataGovernanceEventPublisher dataGovernanceEventPublisher;
    private final DatasetProperties datasetProperties;

    public DatasetCatalogService(DatasetExportService datasetExportService,
                                  DatasetRegistry datasetRegistry,
                                  DataGovernanceEventPublisher dataGovernanceEventPublisher,
                                  DatasetProperties datasetProperties) {
        this.datasetExportService = datasetExportService;
        this.datasetRegistry = datasetRegistry;
        this.dataGovernanceEventPublisher = dataGovernanceEventPublisher;
        this.datasetProperties = datasetProperties;
    }

    public DatasetCatalogDTO registerAllScope() {
        return registerInternal(datasetExportService.datasetMetadata());
    }

    public DatasetCatalogDTO registerStudentScope(Long studentId) {
        return registerInternal(datasetExportService.studentDatasetMetadata(studentId));
    }

    @EventListener
    public void onDatasetExported(DatasetExportedEvent event) {
        if (!datasetProperties.isAutoRegisterOnExport()) {
            return;
        }
        if ("ALL".equalsIgnoreCase(event.scope())) {
            registerAllScope();
        } else {
            registerStudentScope(event.studentId());
        }
    }

    private DatasetCatalogDTO registerInternal(DatasetMetadata metadata) {
        String datasetId = DatasetIdentifiers.idFor(metadata);
        datasetRegistry.register(datasetId, metadata);
        dataGovernanceEventPublisher.datasetRegistered(this, datasetId);
        return DatasetIdentifiers.toDto(metadata);
    }
}
