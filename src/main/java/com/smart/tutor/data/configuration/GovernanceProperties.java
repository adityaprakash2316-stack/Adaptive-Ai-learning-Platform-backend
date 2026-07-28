package com.smart.tutor.data.configuration;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "data.governance")
public class GovernanceProperties {

    private boolean approvalRequired = true;
    private double minimumQualityScore = 0.6;

    public boolean isApprovalRequired() {
        return approvalRequired;
    }

    public void setApprovalRequired(boolean approvalRequired) {
        this.approvalRequired = approvalRequired;
    }

    public double getMinimumQualityScore() {
        return minimumQualityScore;
    }

    public void setMinimumQualityScore(double minimumQualityScore) {
        this.minimumQualityScore = minimumQualityScore;
    }
}
