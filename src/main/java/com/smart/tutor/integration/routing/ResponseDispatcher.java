package com.smart.tutor.integration.routing;

import com.smart.tutor.integration.dto.ClientResponse;
import com.smart.tutor.integration.dto.IntegrationResponse;
import org.springframework.stereotype.Component;

@Component
public class ResponseDispatcher {

    public IntegrationResponse<String> toIntegrationResponse(ClientResponse clientResponse, String correlationId) {
        return new IntegrationResponse<>(
                clientResponse.statusCode(),
                clientResponse.headers(),
                clientResponse.rawBody(),
                clientResponse.isSuccessful(),
                correlationId);
    }
}
