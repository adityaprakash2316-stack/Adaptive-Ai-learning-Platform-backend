package com.smart.tutor.integration.adapter;

import com.smart.tutor.integration.communication.ClientDispatchService;
import com.smart.tutor.integration.dto.IntegrationRequest;
import com.smart.tutor.integration.dto.IntegrationResponse;

public abstract class AbstractServiceAdapter<REQUEST, RESPONSE> implements ServiceAdapter<REQUEST, RESPONSE> {

    protected final ClientDispatchService clientDispatchService;

    protected AbstractServiceAdapter(ClientDispatchService clientDispatchService) {
        this.clientDispatchService = clientDispatchService;
    }

    protected abstract IntegrationRequest toIntegrationRequest(REQUEST request);

    protected abstract RESPONSE toResponse(IntegrationResponse<String> integrationResponse);

    @Override
    public RESPONSE call(REQUEST request) {
        IntegrationRequest integrationRequest = toIntegrationRequest(request);
        IntegrationResponse<String> integrationResponse = clientDispatchService.dispatch(integrationRequest);
        return toResponse(integrationResponse);
    }
}
