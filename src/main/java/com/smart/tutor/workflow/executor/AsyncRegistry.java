package com.smart.tutor.workflow.executor;

import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class AsyncRegistry {

    private final Map<String, AsyncResult<?>> results = new ConcurrentHashMap<>();

    public void track(AsyncContext asyncContext) {
        results.put(asyncContext.operationId(), AsyncResult.pending(asyncContext.operationId()));
    }

    public void complete(String operationId, AsyncResult<?> asyncResult) {
        results.put(operationId, asyncResult);
    }

    public Optional<AsyncResult<?>> find(String operationId) {
        return Optional.ofNullable(results.get(operationId));
    }
}
