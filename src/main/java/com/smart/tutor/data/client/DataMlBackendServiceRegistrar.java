package com.smart.tutor.data.client;

import com.smart.tutor.data.configuration.DataClientProperties;
import com.smart.tutor.integration.registry.ServiceMetadata;
import com.smart.tutor.integration.registry.ServiceRegistry;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.Set;

@Component
public class DataMlBackendServiceRegistrar {

    private final ServiceRegistry serviceRegistry;
    private final DataClientProperties dataClientProperties;

    public DataMlBackendServiceRegistrar(ServiceRegistry serviceRegistry, DataClientProperties dataClientProperties) {
        this.serviceRegistry = serviceRegistry;
        this.dataClientProperties = dataClientProperties;
    }

    @PostConstruct
    public void registerMlBackend() {
        serviceRegistry.register(new ServiceMetadata(
                dataClientProperties.getMlBackendServiceId(),
                "ML Data Governance Backend",
                dataClientProperties.getMlBackendBaseUrl(),
                true,
                Set.of("ml", "data", "governance"),
                Instant.now()));
    }
}
