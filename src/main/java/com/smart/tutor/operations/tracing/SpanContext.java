package com.smart.tutor.operations.tracing;

public record SpanContext(
        String traceId,
        String spanId,
        String parentSpanId,
        String operationName) {
}
