package com.smart.tutor.integration.health;

import com.smart.tutor.integration.client.ClientFactory;
import com.smart.tutor.integration.dto.ClientRequest;
import com.smart.tutor.integration.dto.ClientResponse;
import com.smart.tutor.integration.dto.HealthResponse;
import com.smart.tutor.integration.dto.HttpMethodType;
import com.smart.tutor.integration.registry.ServiceMetadata;
import com.smart.tutor.integration.registry.ServiceRegistry;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.LinkedHashMap;
import java.util.Map;

@Component
public class DependencyHealthService {

    private final ServiceRegistry serviceRegistry;
    private final ClientFactory clientFactory;

    public DependencyHealthService(ServiceRegistry serviceRegistry, ClientFactory clientFactory) {
        this.serviceRegistry = serviceRegistry;
        this.clientFactory = clientFactory;
    }

    public Map<String, HealthResponse> checkAll() {
        Map<String, HealthResponse> results = new LinkedHashMap<>();
        for (ServiceMetadata serviceMetadata : serviceRegistry.findAll()) {
            results.put(serviceMetadata.serviceId(), checkOne(serviceMetadata));
        }
        return results;
    }

    public HealthResponse checkOne(ServiceMetadata serviceMetadata) {
        try {
            RestClient restClient = clientFactory.restClient(serviceMetadata);
            ClientRequest clientRequest = new ClientRequest("/actuator/health", HttpMethodType.GET, Map.of(), null);
            ClientResponse clientResponse = clientFactory.execute(restClient, clientRequest);
            boolean healthy = clientResponse.isSuccessful();
            serviceRegistry.markHealth(serviceMetadata.serviceId(), healthy);
            return healthy
                    ? HealthResponse.up("serviceId", serviceMetadata.serviceId())
                    : HealthResponse.down("serviceId", serviceMetadata.serviceId());
        } catch (Exception exception) {
            serviceRegistry.markHealth(serviceMetadata.serviceId(), false);
            return HealthResponse.down("error", String.valueOf(exception.getMessage()));
        }
    }
}
