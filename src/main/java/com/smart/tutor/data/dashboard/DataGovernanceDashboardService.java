package com.smart.tutor.data.dashboard;

import com.smart.tutor.data.analytics.DatasetAnalyticsService;
import com.smart.tutor.data.analytics.FeatureAnalyticsService;
import com.smart.tutor.data.analytics.GovernanceAnalytics;
import com.smart.tutor.data.analytics.RegistryAnalytics;
import com.smart.tutor.data.analytics.UsageTracker;
import com.smart.tutor.data.catalog.DatasetCatalog;
import com.smart.tutor.data.feature_metadata.FeatureMetadataService;
import com.smart.tutor.data.governance.GovernanceManager;
import org.springframework.stereotype.Component;

import java.time.Instant;

@Component
public class DataGovernanceDashboardService {

    private final DatasetCatalog datasetCatalog;
    private final DatasetAnalyticsService datasetAnalyticsService;
    private final FeatureMetadataService featureMetadataService;
    private final FeatureAnalyticsService featureAnalyticsService;
    private final GovernanceManager governanceManager;
    private final GovernanceAnalytics governanceAnalytics;
    private final RegistryAnalytics registryAnalytics;
    private final UsageTracker usageTracker;

    public DataGovernanceDashboardService(DatasetCatalog datasetCatalog,
                                           DatasetAnalyticsService datasetAnalyticsService,
                                           FeatureMetadataService featureMetadataService,
                                           FeatureAnalyticsService featureAnalyticsService,
                                           GovernanceManager governanceManager,
                                           GovernanceAnalytics governanceAnalytics,
                                           RegistryAnalytics registryAnalytics,
                                           UsageTracker usageTracker) {
        this.datasetCatalog = datasetCatalog;
        this.datasetAnalyticsService = datasetAnalyticsService;
        this.featureMetadataService = featureMetadataService;
        this.featureAnalyticsService = featureAnalyticsService;
        this.governanceManager = governanceManager;
        this.governanceAnalytics = governanceAnalytics;
        this.registryAnalytics = registryAnalytics;
        this.usageTracker = usageTracker;
    }

    public DatasetDashboardDTO datasetDashboard() {
        return new DatasetDashboardDTO(datasetCatalog.listAll(), datasetAnalyticsService.summarize(), Instant.now());
    }

    public FeatureDashboardDTO featureDashboard() {
        return new FeatureDashboardDTO(featureMetadataService.listFeatures(), featureAnalyticsService.countByCategory(), Instant.now());
    }

    public GovernanceDashboardDTO governanceDashboard() {
        return new GovernanceDashboardDTO(governanceManager.currentPolicy(), governanceAnalytics.complianceRate(), Instant.now());
    }

    public RegistryDashboardDTO registryDashboard() {
        return new RegistryDashboardDTO(registryAnalytics.currentStatistics(), Instant.now());
    }

    public AnalyticsDashboardDTO analyticsDashboard() {
        return new AnalyticsDashboardDTO(usageTracker.snapshot(), governanceAnalytics.complianceRate(), Instant.now());
    }
}
