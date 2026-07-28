package com.smart.tutor.integration.correlation;

public final class CorrelationIdHolder {

    private static final ThreadLocal<String> CORRELATION_ID = new ThreadLocal<>();

    private CorrelationIdHolder() {
    }

    public static void set(String correlationId) {
        CORRELATION_ID.set(correlationId);
    }

    public static String get() {
        return CORRELATION_ID.get();
    }

    public static String getOrGenerate() {
        String current = CORRELATION_ID.get();
        if (current == null || current.isBlank()) {
            current = CorrelationIdGenerator.generate();
            CORRELATION_ID.set(current);
        }
        return current;
    }

    public static void clear() {
        CORRELATION_ID.remove();
    }
}
