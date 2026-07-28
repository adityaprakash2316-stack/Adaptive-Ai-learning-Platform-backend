package com.smart.tutor.data.controller;

import com.smart.tutor.data.analytics.DatasetAnalyticsService;
import com.smart.tutor.data.analytics.FeatureAnalyticsService;
import com.smart.tutor.data.analytics.GovernanceAnalytics;
import com.smart.tutor.data.analytics.UsageStatistics;
import com.smart.tutor.data.analytics.UsageTracker;
import com.smart.tutor.data.approval.ApprovalRequest;
import com.smart.tutor.data.approval.DatasetApprovalService;
import com.smart.tutor.data.catalog.DatasetCatalog;
import com.smart.tutor.data.catalog.DatasetCatalogDTO;
import com.smart.tutor.data.catalog.DatasetCatalogService;
import com.smart.tutor.data.catalog.DatasetSummary;
import com.smart.tutor.data.client.HealthClient;
import com.smart.tutor.data.dashboard.AnalyticsDashboardDTO;
import com.smart.tutor.data.dashboard.DataGovernanceDashboardService;
import com.smart.tutor.data.dashboard.DatasetDashboardDTO;
import com.smart.tutor.data.dashboard.FeatureDashboardDTO;
import com.smart.tutor.data.dashboard.GovernanceDashboardDTO;
import com.smart.tutor.data.dashboard.RegistryDashboardDTO;
import com.smart.tutor.data.dataset.DatasetValidator;
import com.smart.tutor.data.feature_metadata.FeatureCategory;
import com.smart.tutor.data.feature_metadata.FeatureMetadata;
import com.smart.tutor.data.feature_metadata.FeatureMetadataService;
import com.smart.tutor.data.governance.GovernanceManager;
import com.smart.tutor.data.governance.GovernancePolicy;
import com.smart.tutor.data.lineage.DatasetLineage;
import com.smart.tutor.data.lineage.FeatureLineage;
import com.smart.tutor.data.lineage.LineageManager;
import com.smart.tutor.data.lineage.PipelineLineage;
import com.smart.tutor.data.metadata.DataValidationReport;
import com.smart.tutor.data.metadata.MetadataValidator;
import com.smart.tutor.data.registry.RegistryManager;
import com.smart.tutor.data.registry.RegistryStatistics;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/data")
public class DataGovernanceController {

    private final DatasetCatalog datasetCatalog;
    private final DatasetCatalogService datasetCatalogService;
    private final FeatureMetadataService featureMetadataService;
    private final RegistryManager registryManager;
    private final GovernanceManager governanceManager;
    private final GovernanceAnalytics governanceAnalytics;
    private final DatasetValidator datasetValidator;
    private final MetadataValidator metadataValidator;
    private final DatasetApprovalService datasetApprovalService;
    private final LineageManager lineageManager;
    private final DatasetAnalyticsService datasetAnalyticsService;
    private final FeatureAnalyticsService featureAnalyticsService;
    private final UsageTracker usageTracker;
    private final DataGovernanceDashboardService dataGovernanceDashboardService;
    private final HealthClient healthClient;

    public DataGovernanceController(DatasetCatalog datasetCatalog,
                                     DatasetCatalogService datasetCatalogService,
                                     FeatureMetadataService featureMetadataService,
                                     RegistryManager registryManager,
                                     GovernanceManager governanceManager,
                                     GovernanceAnalytics governanceAnalytics,
                                     DatasetValidator datasetValidator,
                                     MetadataValidator metadataValidator,
                                     DatasetApprovalService datasetApprovalService,
                                     LineageManager lineageManager,
                                     DatasetAnalyticsService datasetAnalyticsService,
                                     FeatureAnalyticsService featureAnalyticsService,
                                     UsageTracker usageTracker,
                                     DataGovernanceDashboardService dataGovernanceDashboardService,
                                     HealthClient healthClient) {
        this.datasetCatalog = datasetCatalog;
        this.datasetCatalogService = datasetCatalogService;
        this.featureMetadataService = featureMetadataService;
        this.registryManager = registryManager;
        this.governanceManager = governanceManager;
        this.governanceAnalytics = governanceAnalytics;
        this.datasetValidator = datasetValidator;
        this.metadataValidator = metadataValidator;
        this.datasetApprovalService = datasetApprovalService;
        this.lineageManager = lineageManager;
        this.datasetAnalyticsService = datasetAnalyticsService;
        this.featureAnalyticsService = featureAnalyticsService;
        this.usageTracker = usageTracker;
        this.dataGovernanceDashboardService = dataGovernanceDashboardService;
        this.healthClient = healthClient;
    }

    @GetMapping("/catalog")
    public ResponseEntity<List<DatasetCatalogDTO>> catalog() {
        return ResponseEntity.ok(datasetCatalog.listAll());
    }

    @GetMapping("/catalog/summary")
    public ResponseEntity<DatasetSummary> catalogSummary() {
        return ResponseEntity.ok(datasetCatalog.summarize());
    }

    @PostMapping("/catalog/register/all")
    public ResponseEntity<DatasetCatalogDTO> registerAllScope() {
        return ResponseEntity.ok(datasetCatalogService.registerAllScope());
    }

    @PostMapping("/catalog/register/student/{studentId}")
    public ResponseEntity<DatasetCatalogDTO> registerStudentScope(@PathVariable Long studentId) {
        return ResponseEntity.ok(datasetCatalogService.registerStudentScope(studentId));
    }

    @GetMapping("/features")
    public ResponseEntity<List<FeatureMetadata>> features() {
        return ResponseEntity.ok(featureMetadataService.listFeatures());
    }

    @GetMapping("/features/{featureName}")
    public ResponseEntity<FeatureMetadata> feature(@PathVariable String featureName) {
        return ResponseEntity.ok(featureMetadataService.requireFeature(featureName));
    }

    @GetMapping("/registry/statistics")
    public ResponseEntity<RegistryStatistics> registryStatistics() {
        return ResponseEntity.ok(registryManager.statistics());
    }

    @GetMapping("/governance/policy")
    public ResponseEntity<GovernancePolicy> governancePolicy() {
        return ResponseEntity.ok(governanceManager.currentPolicy());
    }

    @PutMapping("/governance/policy")
    public ResponseEntity<GovernancePolicy> updateGovernancePolicy(@RequestBody GovernancePolicy governancePolicy) {
        governanceManager.updatePolicy(governancePolicy);
        return ResponseEntity.ok(governancePolicy);
    }

    @GetMapping("/governance/compliance-rate")
    public ResponseEntity<Map<String, Double>> complianceRate() {
        return ResponseEntity.ok(Map.of("complianceRate", governanceAnalytics.complianceRate()));
    }

    @GetMapping("/validation/dataset/{subjectId}")
    public ResponseEntity<DataValidationReport> datasetValidation(@PathVariable String subjectId) {
        return ResponseEntity.ok(datasetValidator.latestReportFor(subjectId));
    }

    @PostMapping("/validation/metadata")
    public ResponseEntity<DataValidationReport> metadataValidation(@RequestParam String subjectId,
                                                                     @RequestParam String schemaVersion) {
        return ResponseEntity.ok(metadataValidator.validateSchemaVersion(subjectId, schemaVersion));
    }

    @PostMapping("/approvals")
    public ResponseEntity<ApprovalRequest> submitApproval(@RequestParam String datasetId, @RequestParam String requestedBy) {
        return ResponseEntity.ok(datasetApprovalService.submit(datasetId, requestedBy));
    }

    @PostMapping("/approvals/{requestId}/approve")
    public ResponseEntity<ApprovalRequest> approve(@PathVariable String requestId, @RequestParam String approvedBy) {
        return ResponseEntity.ok(datasetApprovalService.approve(requestId, approvedBy));
    }

    @PostMapping("/approvals/{requestId}/reject")
    public ResponseEntity<ApprovalRequest> reject(@PathVariable String requestId) {
        return ResponseEntity.ok(datasetApprovalService.reject(requestId));
    }

    @GetMapping("/approvals/{datasetId}/history")
    public ResponseEntity<List<ApprovalRequest>> approvalHistory(@PathVariable String datasetId) {
        return ResponseEntity.ok(datasetApprovalService.historyFor(datasetId));
    }

    @GetMapping("/lineage/dataset/{datasetId}")
    public ResponseEntity<DatasetLineage> datasetLineage(@PathVariable String datasetId) {
        return lineageManager.datasetLineage(datasetId).map(ResponseEntity::ok).orElseGet(() -> ResponseEntity.notFound().build());
    }

    @GetMapping("/lineage/feature/{featureName}")
    public ResponseEntity<FeatureLineage> featureLineage(@PathVariable String featureName) {
        return lineageManager.featureLineage(featureName).map(ResponseEntity::ok).orElseGet(() -> ResponseEntity.notFound().build());
    }

    @GetMapping("/lineage/pipeline/{pipelineId}")
    public ResponseEntity<PipelineLineage> pipelineLineage(@PathVariable String pipelineId) {
        return lineageManager.pipelineLineage(pipelineId).map(ResponseEntity::ok).orElseGet(() -> ResponseEntity.notFound().build());
    }

    @GetMapping("/analytics/datasets")
    public ResponseEntity<DatasetSummary> datasetAnalytics() {
        return ResponseEntity.ok(datasetAnalyticsService.summarize());
    }

    @GetMapping("/analytics/features")
    public ResponseEntity<Map<FeatureCategory, Long>> featureAnalytics() {
        return ResponseEntity.ok(featureAnalyticsService.countByCategory());
    }

    @GetMapping("/analytics/usage")
    public ResponseEntity<UsageStatistics> usageAnalytics() {
        return ResponseEntity.ok(usageTracker.snapshot());
    }

    @GetMapping("/dashboard/datasets")
    public ResponseEntity<DatasetDashboardDTO> datasetDashboard() {
        return ResponseEntity.ok(dataGovernanceDashboardService.datasetDashboard());
    }

    @GetMapping("/dashboard/features")
    public ResponseEntity<FeatureDashboardDTO> featureDashboard() {
        return ResponseEntity.ok(dataGovernanceDashboardService.featureDashboard());
    }

    @GetMapping("/dashboard/governance")
    public ResponseEntity<GovernanceDashboardDTO> governanceDashboard() {
        return ResponseEntity.ok(dataGovernanceDashboardService.governanceDashboard());
    }

    @GetMapping("/dashboard/registry")
    public ResponseEntity<RegistryDashboardDTO> registryDashboard() {
        return ResponseEntity.ok(dataGovernanceDashboardService.registryDashboard());
    }

    @GetMapping("/dashboard/analytics")
    public ResponseEntity<AnalyticsDashboardDTO> analyticsDashboard() {
        return ResponseEntity.ok(dataGovernanceDashboardService.analyticsDashboard());
    }

    @GetMapping("/admin/ml-backend-health")
    public ResponseEntity<Map<String, Boolean>> mlBackendHealth() {
        return ResponseEntity.ok(Map.of("healthy", healthClient.isMlBackendHealthy()));
    }
}
