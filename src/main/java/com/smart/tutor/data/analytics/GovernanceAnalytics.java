package com.smart.tutor.data.analytics;

import com.smart.tutor.data.governance.ComplianceChecker;
import com.smart.tutor.data.registry.DatasetRegistry;
import org.springframework.stereotype.Component;

@Component
public class GovernanceAnalytics {

    private final DatasetRegistry datasetRegistry;
    private final ComplianceChecker complianceChecker;

    public GovernanceAnalytics(DatasetRegistry datasetRegistry, ComplianceChecker complianceChecker) {
        this.datasetRegistry = datasetRegistry;
        this.complianceChecker = complianceChecker;
    }

    public double complianceRate() {
        var all = datasetRegistry.findAll();
        if (all.isEmpty()) {
            return 1.0;
        }
        long compliantCount = all.stream().filter(complianceChecker::isCompliant).count();
        return (double) compliantCount / all.size();
    }
}
