package com.smart.tutor.integration.registry;

import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

@Component
public class InMemoryServiceRegistry implements ServiceRegistry {

    private final Map<String, ServiceMetadata> services = new ConcurrentHashMap<>();

    @Override
    public void register(ServiceMetadata serviceMetadata) {
        services.put(serviceMetadata.serviceId(), serviceMetadata);
    }

    @Override
    public void deregister(String serviceId) {
        services.remove(serviceId);
    }

    @Override
    public Optional<ServiceMetadata> find(String serviceId) {
        return Optional.ofNullable(services.get(serviceId));
    }

    @Override
    public List<ServiceMetadata> findAll() {
        return List.copyOf(services.values());
    }

    @Override
    public List<ServiceMetadata> findByTag(String tag) {
        return services.values().stream()
                .filter(service -> service.tags().contains(tag))
                .collect(Collectors.toList());
    }

    @Override
    public void markHealth(String serviceId, boolean healthy) {
        services.computeIfPresent(serviceId, (id, existing) -> existing.withHealthy(healthy));
    }
}
