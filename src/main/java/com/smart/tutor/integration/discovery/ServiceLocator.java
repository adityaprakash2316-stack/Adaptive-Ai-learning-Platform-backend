package com.smart.tutor.integration.discovery;

import com.smart.tutor.integration.registry.ServiceMetadata;

public interface ServiceLocator {

    ServiceMetadata locate(String serviceId);
}
