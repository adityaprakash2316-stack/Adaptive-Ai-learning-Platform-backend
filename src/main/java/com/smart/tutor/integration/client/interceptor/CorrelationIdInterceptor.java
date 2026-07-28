package com.smart.tutor.integration.client.interceptor;

import com.smart.tutor.integration.correlation.CorrelationIdHolder;
import org.springframework.http.HttpRequest;
import org.springframework.http.client.ClientHttpRequestExecution;
import org.springframework.http.client.ClientHttpRequestInterceptor;
import org.springframework.http.client.ClientHttpResponse;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
public class CorrelationIdInterceptor implements ClientHttpRequestInterceptor {

    @Override
    public ClientHttpResponse intercept(HttpRequest request, byte[] body, ClientHttpRequestExecution execution)
            throws IOException {
        String correlationId = CorrelationIdHolder.getOrGenerate();
        request.getHeaders().add("X-Correlation-Id", correlationId);
        return execution.execute(request, body);
    }
}
