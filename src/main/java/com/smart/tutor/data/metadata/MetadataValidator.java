package com.smart.tutor.data.metadata;

import com.smart.tutor.data.events.DataGovernanceEventPublisher;
import com.smart.tutor.service.feature.FeatureSchema;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Component
public class MetadataValidator {

    private final DataGovernanceEventPublisher dataGovernanceEventPublisher;

    public MetadataValidator(DataGovernanceEventPublisher dataGovernanceEventPublisher) {
        this.dataGovernanceEventPublisher = dataGovernanceEventPublisher;
    }

    public DataValidationReport validateSchemaVersion(String subjectId, String schemaVersion) {
        List<String> findings = new ArrayList<>();
        if (schemaVersion == null || !schemaVersion.equals(FeatureSchema.SCHEMA_VERSION)) {
            findings.add("Schema version mismatch: expected " + FeatureSchema.SCHEMA_VERSION + " but found " + schemaVersion);
        }
        boolean valid = findings.isEmpty();
        dataGovernanceEventPublisher.metadataValidated(this, subjectId, valid);
        return new DataValidationReport(subjectId, valid, findings, Instant.now());
    }
}
