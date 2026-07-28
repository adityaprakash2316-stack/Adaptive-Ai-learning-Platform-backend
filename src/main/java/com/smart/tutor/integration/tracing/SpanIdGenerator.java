package com.smart.tutor.integration.tracing;

import java.util.UUID;

public final class SpanIdGenerator {

    private SpanIdGenerator() {
    }

    public static String generate() {
        return UUID.randomUUID().toString().replace("-", "").substring(0, 16);
    }
}
