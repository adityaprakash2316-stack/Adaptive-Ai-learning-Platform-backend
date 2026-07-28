package com.smart.tutor.integration.registry;

import java.util.List;
import java.util.Optional;

public interface ServiceRegistry {

    void register(ServiceMetadata serviceMetadata);

    void deregister(String serviceId);

    Optional<ServiceMetadata> find(String serviceId);

    List<ServiceMetadata> findAll();

    List<ServiceMetadata> findByTag(String tag);

    void markHealth(String serviceId, boolean healthy);
}
