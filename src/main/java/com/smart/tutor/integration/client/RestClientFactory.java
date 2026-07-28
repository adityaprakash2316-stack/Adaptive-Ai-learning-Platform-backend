package com.smart.tutor.integration.client;

import com.smart.tutor.integration.dto.ClientRequest;
import com.smart.tutor.integration.dto.ClientResponse;
import com.smart.tutor.integration.exception.CommunicationException;
import com.smart.tutor.integration.properties.ClientProperties;
import com.smart.tutor.integration.registry.ServiceMetadata;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.http.client.ClientHttpRequestInterceptor;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.reactive.function.client.WebClient;

import java.net.http.HttpClient;
import java.util.List;

@Component
public class RestClientFactory implements ClientFactory {

    private final ClientProperties clientProperties;
    private final List<ClientHttpRequestInterceptor> interceptors;
    private final WebClientFactory webClientFactory;

    public RestClientFactory(ClientProperties clientProperties,
                              List<ClientHttpRequestInterceptor> interceptors,
                              WebClientFactory webClientFactory) {
        this.clientProperties = clientProperties;
        this.interceptors = interceptors;
        this.webClientFactory = webClientFactory;
    }

    @Override
    public RestClient restClient(ServiceMetadata serviceMetadata) {
        HttpClient httpClient = HttpClient.newBuilder()
                .connectTimeout(clientProperties.getConnectTimeout())
                .build();
        JdkClientHttpRequestFactory requestFactory = new JdkClientHttpRequestFactory(httpClient);
        requestFactory.setReadTimeout(clientProperties.getReadTimeout());
        return RestClient.builder()
                .baseUrl(serviceMetadata.baseUrl())
                .requestFactory(requestFactory)
                .requestInterceptors(list -> list.addAll(interceptors))
                .build();
    }

    @Override
    public WebClient webClient(ServiceMetadata serviceMetadata) {
        return webClientFactory.create(serviceMetadata);
    }

    @Override
    public ClientResponse execute(RestClient restClient, ClientRequest clientRequest) {
        HttpHeaders httpHeaders = RequestBuilder.buildHeaders(clientRequest.headers());
        HttpMethod httpMethod = HttpMethod.valueOf(clientRequest.method().name());
        try {
            RestClient.RequestBodySpec spec = restClient.method(httpMethod)
                    .uri(clientRequest.uri())
                    .headers(headers -> headers.addAll(httpHeaders));
            if (clientRequest.body() != null) {
                spec = spec.body(clientRequest.body());
            }
            ResponseEntity<String> responseEntity = spec.retrieve().toEntity(String.class);
            return new ClientResponse(
                    responseEntity.getStatusCode().value(),
                    responseEntity.getHeaders().toSingleValueMap(),
                    responseEntity.getBody());
        } catch (RestClientResponseException exception) {
            return new ClientResponse(
                    exception.getStatusCode().value(),
                    exception.getResponseHeaders() == null ? java.util.Map.of() : exception.getResponseHeaders().toSingleValueMap(),
                    exception.getResponseBodyAsString());
        } catch (Exception exception) {
            throw new CommunicationException("Failed to execute client request against " + clientRequest.uri(), exception);
        }
    }
}
