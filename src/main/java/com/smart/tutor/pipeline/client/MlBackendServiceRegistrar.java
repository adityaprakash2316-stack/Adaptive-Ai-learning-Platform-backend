package com.smart.tutor.pipeline.client;

import com.smart.tutor.integration.registry.ServiceMetadata;
import com.smart.tutor.integration.registry.ServiceRegistry;
import com.smart.tutor.pipeline.configuration.PipelineClientProperties;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.Set;

@Component
public class MlBackendServiceRegistrar {

    private final ServiceRegistry serviceRegistry;
    private final PipelineClientProperties pipelineClientProperties;

    public MlBackendServiceRegistrar(ServiceRegistry serviceRegistry, PipelineClientProperties pipelineClientProperties) {
        this.serviceRegistry = serviceRegistry;
        this.pipelineClientProperties = pipelineClientProperties;
    }

    @PostConstruct
    public void registerMlBackend() {
        serviceRegistry.register(new ServiceMetadata(
                pipelineClientProperties.getMlBackendServiceId(),
                "ML Pipeline Backend",
                pipelineClientProperties.getMlBackendBaseUrl(),
                true,
                Set.of("ml", "pipeline"),
                Instant.now()));
    }
}
