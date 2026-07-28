package com.smart.tutor.integration.tracing;

public record TraceContext(
        String traceId,
        String spanId,
        String parentSpanId) {

    public static TraceContext root() {
        return new TraceContext(SpanIdGenerator.generate(), SpanIdGenerator.generate(), null);
    }

    public TraceContext child() {
        return new TraceContext(traceId, SpanIdGenerator.generate(), spanId);
    }
}
