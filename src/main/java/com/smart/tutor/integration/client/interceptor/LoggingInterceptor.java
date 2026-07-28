package com.smart.tutor.integration.client.interceptor;

import com.smart.tutor.integration.logging.StructuredLogger;
import org.springframework.http.HttpRequest;
import org.springframework.http.client.ClientHttpRequestExecution;
import org.springframework.http.client.ClientHttpRequestInterceptor;
import org.springframework.http.client.ClientHttpResponse;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.Map;

@Component
public class LoggingInterceptor implements ClientHttpRequestInterceptor {

    private final StructuredLogger structuredLogger;

    public LoggingInterceptor(StructuredLogger structuredLogger) {
        this.structuredLogger = structuredLogger;
    }

    @Override
    public ClientHttpResponse intercept(HttpRequest request, byte[] body, ClientHttpRequestExecution execution)
            throws IOException {
        long startedAt = System.nanoTime();
        structuredLogger.info("client.request", Map.of(
                "method", request.getMethod() == null ? "" : request.getMethod().name(),
                "uri", request.getURI().toString()));
        ClientHttpResponse response = execution.execute(request, body);
        long durationMs = (System.nanoTime() - startedAt) / 1_000_000;
        structuredLogger.info("client.response", Map.of(
                "uri", request.getURI().toString(),
                "status", response.getStatusCode().value(),
                "durationMs", durationMs));
        return response;
    }
}
