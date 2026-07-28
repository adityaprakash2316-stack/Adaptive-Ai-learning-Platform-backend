package com.smart.tutor.integration.tracing;

public final class TraceContextHolder {

    private static final ThreadLocal<TraceContext> TRACE_CONTEXT = new ThreadLocal<>();

    private TraceContextHolder() {
    }

    public static void set(TraceContext traceContext) {
        TRACE_CONTEXT.set(traceContext);
    }

    public static TraceContext getOrCreate() {
        TraceContext current = TRACE_CONTEXT.get();
        if (current == null) {
            current = TraceContext.root();
            TRACE_CONTEXT.set(current);
        }
        return current;
    }

    public static void clear() {
        TRACE_CONTEXT.remove();
    }
}
