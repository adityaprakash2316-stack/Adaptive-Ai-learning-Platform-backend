package com.smart.tutor.data.governance;

import com.smart.tutor.service.behavior.DatasetMetadata;

import java.time.Instant;
import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class GovernanceValidator {

    private final ComplianceChecker complianceChecker;

    public GovernanceValidator(ComplianceChecker complianceChecker) {
        this.complianceChecker = complianceChecker;
    }

    public GovernanceReport validate(String subjectId, DatasetMetadata datasetMetadata) {
        boolean compliant = complianceChecker.isCompliant(datasetMetadata);
        List<String> violations = compliant
                ? List.of()
                : List.of("Quality score " + datasetMetadata.qualityScore() + " is below the governance threshold");
        return new GovernanceReport(subjectId, compliant, violations, Instant.now());
    }
}
