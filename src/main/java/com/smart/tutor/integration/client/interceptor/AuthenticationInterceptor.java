package com.smart.tutor.integration.client.interceptor;

import com.smart.tutor.integration.security.ApiKeyProvider;
import org.springframework.http.HttpRequest;
import org.springframework.http.client.ClientHttpRequestExecution;
import org.springframework.http.client.ClientHttpRequestInterceptor;
import org.springframework.http.client.ClientHttpResponse;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.Optional;

@Component
public class AuthenticationInterceptor implements ClientHttpRequestInterceptor {

    private final ApiKeyProvider apiKeyProvider;

    public AuthenticationInterceptor(ApiKeyProvider apiKeyProvider) {
        this.apiKeyProvider = apiKeyProvider;
    }

    @Override
    public ClientHttpResponse intercept(HttpRequest request, byte[] body, ClientHttpRequestExecution execution)
            throws IOException {
        Optional<String> apiKey = apiKeyProvider.apiKey(request.getURI().getHost());
        apiKey.ifPresent(key -> request.getHeaders().add("Authorization", "Bearer " + key));
        return execution.execute(request, body);
    }
}
