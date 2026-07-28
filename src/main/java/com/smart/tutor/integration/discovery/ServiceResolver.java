package com.smart.tutor.integration.discovery;

import com.smart.tutor.integration.registry.ServiceMetadata;

import java.util.Optional;

public interface ServiceResolver {

    Optional<ServiceMetadata> resolve(String serviceId);
}
