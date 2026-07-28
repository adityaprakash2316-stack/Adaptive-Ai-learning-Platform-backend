package com.smart.tutor.integration.resilience.timeout;

import com.smart.tutor.integration.properties.TimeoutProperties;
import org.springframework.stereotype.Component;

import java.util.concurrent.Callable;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;

@Component
public class TimeoutExecutor {

    private final TimeoutProperties timeoutProperties;

    public TimeoutExecutor(TimeoutProperties timeoutProperties) {
        this.timeoutProperties = timeoutProperties;
    }

    public <T> T executeWithTimeout(Callable<T> callable) {
        return executeWithTimeout(callable, timeoutProperties.getDefaultTimeout().toMillis());
    }

    public <T> T executeWithTimeout(Callable<T> callable, long timeoutMillis) {
        CompletableFuture<T> future = CompletableFuture.supplyAsync(() -> {
            try {
                return callable.call();
            } catch (Exception exception) {
                throw new RuntimeException(exception);
            }
        });
        try {
            return future.get(timeoutMillis, TimeUnit.MILLISECONDS);
        } catch (java.util.concurrent.TimeoutException timeoutException) {
            future.cancel(true);
            throw new com.smart.tutor.integration.exception.TimeoutException(
                    "Operation exceeded timeout of " + timeoutMillis + "ms", timeoutException);
        } catch (InterruptedException interruptedException) {
            Thread.currentThread().interrupt();
            throw new com.smart.tutor.integration.exception.TimeoutException("Operation interrupted", interruptedException);
        } catch (ExecutionException executionException) {
            throw new com.smart.tutor.integration.exception.CommunicationException(
                    "Operation failed during execution", executionException.getCause());
        }
    }
}
