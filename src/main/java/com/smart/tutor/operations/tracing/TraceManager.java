package com.smart.tutor.operations.tracing;

import com.smart.tutor.integration.tracing.TraceContext;
import com.smart.tutor.integration.tracing.TraceContextHolder;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.List;

@Component
public class TraceManager {

    private final Map<String, List<ExecutionTrace>> executionsByTrace = new ConcurrentHashMap<>();

    public SpanContext startSpan(String operationName) {
        TraceContext traceContext = TraceContextHolder.getOrCreate();
        return new SpanContext(traceContext.traceId(), traceContext.spanId(), traceContext.parentSpanId(), operationName);
    }

    public ExecutionTrace recordExecution(SpanContext spanContext, Instant startedAt, boolean success) {
        ExecutionTrace executionTrace = new ExecutionTrace(spanContext, startedAt, Instant.now(), success);
        executionsByTrace.computeIfAbsent(spanContext.traceId(), key -> new CopyOnWriteArrayList<>()).add(executionTrace);
        return executionTrace;
    }

    public OperationTrace operationTrace(String traceId, String operationName) {
        return new OperationTrace(traceId, operationName, executionsByTrace.getOrDefault(traceId, List.of()));
    }

    public void clearTrace(String traceId) {
        executionsByTrace.remove(traceId);
    }
}
