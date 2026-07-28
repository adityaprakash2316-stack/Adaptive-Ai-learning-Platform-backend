package com.smart.tutor.integration.client.interceptor;

import com.smart.tutor.integration.properties.RetryProperties;
import org.springframework.http.HttpRequest;
import org.springframework.http.client.ClientHttpRequestExecution;
import org.springframework.http.client.ClientHttpRequestInterceptor;
import org.springframework.http.client.ClientHttpResponse;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
public class RetryInterceptor implements ClientHttpRequestInterceptor {

    private final RetryProperties retryProperties;

    public RetryInterceptor(RetryProperties retryProperties) {
        this.retryProperties = retryProperties;
    }

    @Override
    public ClientHttpResponse intercept(HttpRequest request, byte[] body, ClientHttpRequestExecution execution)
            throws IOException {
        if (!retryProperties.isEnabled() || request.getMethod() == null || !request.getMethod().matches("GET")) {
            return execution.execute(request, body);
        }
        int attempts = 0;
        IOException lastException = null;
        while (attempts < retryProperties.getMaxAttempts()) {
            attempts++;
            try {
                return execution.execute(request, body);
            } catch (IOException exception) {
                lastException = exception;
                sleepQuietly(retryProperties.getWaitDuration().toMillis());
            }
        }
        throw lastException;
    }

    private void sleepQuietly(long millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException interruptedException) {
            Thread.currentThread().interrupt();
        }
    }
}
