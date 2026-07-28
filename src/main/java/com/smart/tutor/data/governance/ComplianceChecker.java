package com.smart.tutor.data.governance;

import com.smart.tutor.service.behavior.DatasetMetadata;
import org.springframework.stereotype.Component;

@Component
public class ComplianceChecker {

    private final GovernanceManager governanceManager;

    public ComplianceChecker(GovernanceManager governanceManager) {
        this.governanceManager = governanceManager;
    }

    public boolean isCompliant(DatasetMetadata datasetMetadata) {
        return datasetMetadata.qualityScore() >= governanceManager.currentPolicy().minimumQualityScore();
    }
}
