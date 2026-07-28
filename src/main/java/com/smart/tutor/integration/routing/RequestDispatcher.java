package com.smart.tutor.integration.routing;

import com.smart.tutor.integration.client.ClientFactory;
import com.smart.tutor.integration.dto.ClientRequest;
import com.smart.tutor.integration.dto.ClientResponse;
import com.smart.tutor.integration.dto.IntegrationRequest;
import com.smart.tutor.integration.registry.ServiceMetadata;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class RequestDispatcher {

    private final RequestRouter requestRouter;
    private final ClientFactory clientFactory;

    public RequestDispatcher(RequestRouter requestRouter, ClientFactory clientFactory) {
        this.requestRouter = requestRouter;
        this.clientFactory = clientFactory;
    }

    public ClientResponse dispatch(IntegrationRequest integrationRequest) {
        ServiceMetadata target = requestRouter.resolveTarget(integrationRequest.targetServiceId());
        RestClient restClient = clientFactory.restClient(target);
        ClientRequest clientRequest = new ClientRequest(
                integrationRequest.path(),
                integrationRequest.method(),
                integrationRequest.headers(),
                integrationRequest.body());
        return clientFactory.execute(restClient, clientRequest);
    }
}
