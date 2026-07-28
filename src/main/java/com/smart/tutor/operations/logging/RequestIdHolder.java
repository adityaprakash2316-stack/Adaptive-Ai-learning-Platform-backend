package com.smart.tutor.operations.logging;

import java.util.UUID;

public final class RequestIdHolder {

    private static final ThreadLocal<String> REQUEST_ID = new ThreadLocal<>();

    private RequestIdHolder() {
    }

    public static void set(String requestId) {
        REQUEST_ID.set(requestId);
    }

    public static String getOrGenerate() {
        String current = REQUEST_ID.get();
        if (current == null || current.isBlank()) {
            current = UUID.randomUUID().toString();
            REQUEST_ID.set(current);
        }
        return current;
    }

    public static void clear() {
        REQUEST_ID.remove();
    }
}
