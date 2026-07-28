package com.smart.tutor.integration.client;

import com.smart.tutor.integration.correlation.CorrelationIdHolder;
import com.smart.tutor.integration.properties.ClientProperties;
import com.smart.tutor.integration.registry.ServiceMetadata;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

@Component
public class WebClientFactory {

    private final ClientProperties clientProperties;

    public WebClientFactory(ClientProperties clientProperties) {
        this.clientProperties = clientProperties;
    }

    public WebClient create(ServiceMetadata serviceMetadata) {
        return WebClient.builder()
                .baseUrl(serviceMetadata.baseUrl())
                .filter((request, next) -> {
                    String correlationId = CorrelationIdHolder.getOrGenerate();
                    var mutated = org.springframework.web.reactive.function.client.ClientRequest.from(request)
                            .header("X-Correlation-Id", correlationId)
                            .build();
                    return next.exchange(mutated);
                })
                .build();
    }
}
