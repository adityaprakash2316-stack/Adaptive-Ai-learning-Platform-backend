package com.smart.tutor.integration.gateway;

import com.smart.tutor.integration.communication.ClientDispatchService;
import com.smart.tutor.integration.dto.IntegrationRequest;
import com.smart.tutor.integration.dto.IntegrationResponse;
import com.smart.tutor.integration.gateway.dto.GatewayRequest;
import com.smart.tutor.integration.gateway.dto.GatewayResponse;
import org.springframework.stereotype.Component;

@Component
public class GatewayService {

    private final ClientDispatchService clientDispatchService;

    public GatewayService(ClientDispatchService clientDispatchService) {
        this.clientDispatchService = clientDispatchService;
    }

    public GatewayResponse handle(GatewayRequest gatewayRequest) {
        IntegrationRequest integrationRequest = new IntegrationRequest(
                gatewayRequest.targetServiceId(),
                gatewayRequest.path(),
                gatewayRequest.method(),
                gatewayRequest.headers(),
                java.util.Map.of(),
                gatewayRequest.body(),
                null);
        IntegrationResponse<String> integrationResponse = clientDispatchService.dispatch(integrationRequest);
        return new GatewayResponse(
                integrationResponse.statusCode(),
                integrationResponse.body(),
                integrationResponse.success(),
                integrationResponse.correlationId());
    }
}
