package com.smart.tutor.integration.monitoring;

import com.smart.tutor.integration.dto.ServiceInfoResponse;
import com.smart.tutor.integration.health.DependencyHealthService;
import com.smart.tutor.integration.registry.ServiceMetadata;
import com.smart.tutor.integration.registry.ServiceRegistry;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.List;

@Component
public class ServiceStatusDashboardService {

    private final ServiceRegistry serviceRegistry;
    private final DependencyHealthService dependencyHealthService;

    public ServiceStatusDashboardService(ServiceRegistry serviceRegistry, DependencyHealthService dependencyHealthService) {
        this.serviceRegistry = serviceRegistry;
        this.dependencyHealthService = dependencyHealthService;
    }

    public ServiceStatusDashboardResponse buildDashboard() {
        dependencyHealthService.checkAll();
        List<ServiceMetadata> services = serviceRegistry.findAll();
        List<ServiceInfoResponse> serviceInfoResponses = services.stream()
                .map(service -> new ServiceInfoResponse(
                        service.serviceId(), service.displayName(), service.baseUrl(), service.healthy(), service.tags()))
                .toList();
        long healthyCount = serviceInfoResponses.stream().filter(ServiceInfoResponse::healthy).count();
        long unhealthyCount = serviceInfoResponses.size() - healthyCount;
        return new ServiceStatusDashboardResponse(serviceInfoResponses, healthyCount, unhealthyCount, Instant.now());
    }
}
