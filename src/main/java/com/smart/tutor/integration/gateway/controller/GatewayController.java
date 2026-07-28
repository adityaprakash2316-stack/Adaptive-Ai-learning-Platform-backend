package com.smart.tutor.integration.gateway.controller;

import com.smart.tutor.integration.dto.HealthResponse;
import com.smart.tutor.integration.dto.ServiceInfoResponse;
import com.smart.tutor.integration.gateway.AggregationService;
import com.smart.tutor.integration.gateway.GatewayService;
import com.smart.tutor.integration.gateway.dto.GatewayRequest;
import com.smart.tutor.integration.gateway.dto.GatewayResponse;
import com.smart.tutor.integration.gateway.dto.UnifiedApiResponse;
import com.smart.tutor.integration.health.DependencyHealthService;
import com.smart.tutor.integration.monitoring.ApplicationMetricsSnapshot;
import com.smart.tutor.integration.monitoring.IntegrationMetricsService;
import com.smart.tutor.integration.monitoring.ServiceStatusDashboardResponse;
import com.smart.tutor.integration.monitoring.ServiceStatusDashboardService;
import com.smart.tutor.integration.registry.ServiceMetadata;
import com.smart.tutor.integration.registry.ServiceRegistry;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/integration/gateway")
public class GatewayController {

    private final GatewayService gatewayService;
    private final AggregationService aggregationService;
    private final ServiceRegistry serviceRegistry;
    private final DependencyHealthService dependencyHealthService;
    private final ServiceStatusDashboardService serviceStatusDashboardService;
    private final IntegrationMetricsService integrationMetricsService;

    public GatewayController(GatewayService gatewayService,
                              AggregationService aggregationService,
                              ServiceRegistry serviceRegistry,
                              DependencyHealthService dependencyHealthService,
                              ServiceStatusDashboardService serviceStatusDashboardService,
                              IntegrationMetricsService integrationMetricsService) {
        this.gatewayService = gatewayService;
        this.aggregationService = aggregationService;
        this.serviceRegistry = serviceRegistry;
        this.dependencyHealthService = dependencyHealthService;
        this.serviceStatusDashboardService = serviceStatusDashboardService;
        this.integrationMetricsService = integrationMetricsService;
    }

    @PostMapping("/dispatch")
    public ResponseEntity<GatewayResponse> dispatch(@Valid @RequestBody GatewayRequest gatewayRequest) {
        return ResponseEntity.ok(gatewayService.handle(gatewayRequest));
    }

    @PostMapping("/aggregate")
    public ResponseEntity<UnifiedApiResponse<Map<String, GatewayResponse>>> aggregate(
            @Valid @RequestBody List<GatewayRequest> gatewayRequests) {
        return ResponseEntity.ok(aggregationService.aggregate(gatewayRequests));
    }

    @GetMapping("/services")
    public ResponseEntity<List<ServiceMetadata>> listServices() {
        return ResponseEntity.ok(serviceRegistry.findAll());
    }

    @GetMapping("/services/{serviceId}")
    public ResponseEntity<ServiceInfoResponse> getService(@PathVariable String serviceId) {
        return serviceRegistry.find(serviceId)
                .map(service -> new ServiceInfoResponse(
                        service.serviceId(), service.displayName(), service.baseUrl(), service.healthy(), service.tags()))
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @GetMapping("/health/dependencies")
    public ResponseEntity<Map<String, HealthResponse>> dependencyHealth() {
        return ResponseEntity.ok(dependencyHealthService.checkAll());
    }

    @GetMapping("/status/dashboard")
    public ResponseEntity<ServiceStatusDashboardResponse> statusDashboard() {
        return ResponseEntity.ok(serviceStatusDashboardService.buildDashboard());
    }

    @GetMapping("/metrics")
    public ResponseEntity<ApplicationMetricsSnapshot> metrics() {
        return ResponseEntity.ok(integrationMetricsService.currentSnapshot());
    }
}
