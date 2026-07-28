package com.smart.tutor.integration.client;

import com.smart.tutor.integration.dto.ClientRequest;
import com.smart.tutor.integration.dto.ClientResponse;
import com.smart.tutor.integration.registry.ServiceMetadata;
import org.springframework.web.client.RestClient;
import org.springframework.web.reactive.function.client.WebClient;

public interface ClientFactory {

    RestClient restClient(ServiceMetadata serviceMetadata);

    WebClient webClient(ServiceMetadata serviceMetadata);

    ClientResponse execute(RestClient restClient, ClientRequest clientRequest);
}
