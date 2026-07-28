package com.smart.tutor.data.dashboard;

import com.smart.tutor.data.analytics.UsageStatistics;

import java.time.Instant;

public record AnalyticsDashboardDTO(
        UsageStatistics usageStatistics,
        double governanceComplianceRate,
        Instant generatedAt) {
}
