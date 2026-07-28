package com.smart.tutor.integration.discovery;

import com.smart.tutor.integration.exception.ServiceUnavailableException;
import com.smart.tutor.integration.registry.ServiceMetadata;
import com.smart.tutor.integration.registry.ServiceRegistry;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
public class DefaultServiceResolver implements ServiceResolver, ServiceLocator {

    private final ServiceRegistry serviceRegistry;

    public DefaultServiceResolver(ServiceRegistry serviceRegistry) {
        this.serviceRegistry = serviceRegistry;
    }

    @Override
    public Optional<ServiceMetadata> resolve(String serviceId) {
        return serviceRegistry.find(serviceId);
    }

    @Override
    public ServiceMetadata locate(String serviceId) {
        ServiceMetadata serviceMetadata = serviceRegistry.find(serviceId)
                .orElseThrow(() -> new ServiceUnavailableException(serviceId, "Service not registered: " + serviceId));
        if (!serviceMetadata.healthy()) {
            throw new ServiceUnavailableException(serviceId, "Service currently unhealthy: " + serviceId);
        }
        return serviceMetadata;
    }
}
