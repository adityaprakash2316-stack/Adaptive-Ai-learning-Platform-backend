package com.smart.tutor.integration.gateway;

import com.smart.tutor.integration.correlation.CorrelationIdHolder;
import com.smart.tutor.integration.gateway.dto.GatewayRequest;
import com.smart.tutor.integration.gateway.dto.GatewayResponse;
import com.smart.tutor.integration.gateway.dto.UnifiedApiResponse;
import org.springframework.stereotype.Component;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

@Component
public class AggregationService {

    private final GatewayService gatewayService;

    public AggregationService(GatewayService gatewayService) {
        this.gatewayService = gatewayService;
    }

    public UnifiedApiResponse<Map<String, GatewayResponse>> aggregate(List<GatewayRequest> gatewayRequests) {
        String correlationId = CorrelationIdHolder.getOrGenerate();
        Map<String, CompletableFuture<GatewayResponse>> futures = new LinkedHashMap<>();
        for (GatewayRequest gatewayRequest : gatewayRequests) {
            futures.put(gatewayRequest.targetServiceId(),
                    CompletableFuture.supplyAsync(() -> gatewayService.handle(gatewayRequest)));
        }
        Map<String, GatewayResponse> results = new LinkedHashMap<>();
        futures.forEach((serviceId, future) -> results.put(serviceId, future.join()));
        return UnifiedApiResponse.success(results, correlationId);
    }
}
