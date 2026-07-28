package com.smart.tutor.workflow.executor;

import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

import java.util.function.Supplier;

@Component
public class AsyncExecutorService {

    private final AsyncRegistry asyncRegistry;

    public AsyncExecutorService(AsyncRegistry asyncRegistry) {
        this.asyncRegistry = asyncRegistry;
    }

    public <T> AsyncContext submit(String correlationId, Supplier<T> operation) {
        AsyncContext asyncContext = AsyncContext.submit(correlationId);
        asyncRegistry.track(asyncContext);
        runAsync(asyncContext.operationId(), operation);
        return asyncContext;
    }

    @Async("workflowTaskExecutor")
    public <T> void runAsync(String operationId, Supplier<T> operation) {
        try {
            T value = operation.get();
            asyncRegistry.complete(operationId, AsyncResult.success(operationId, value));
        } catch (Exception exception) {
            asyncRegistry.complete(operationId, AsyncResult.failure(operationId, String.valueOf(exception.getMessage())));
        }
    }
}
