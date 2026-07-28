package com.smart.tutor.integration.routing;

import com.smart.tutor.integration.discovery.ServiceLocator;
import com.smart.tutor.integration.registry.ServiceMetadata;
import org.springframework.stereotype.Component;

@Component
public class RequestRouter {

    private final ServiceLocator serviceLocator;

    public RequestRouter(ServiceLocator serviceLocator) {
        this.serviceLocator = serviceLocator;
    }

    public ServiceMetadata resolveTarget(String targetServiceId) {
        return serviceLocator.locate(targetServiceId);
    }
}
