package com.smart.tutor.operations.tracing;

import java.time.Instant;

public record ExecutionTrace(
        SpanContext spanContext,
        Instant startedAt,
        Instant endedAt,
        boolean success) {

    public long durationMillis() {
        if (startedAt == null || endedAt == null) {
            return 0L;
        }
        return endedAt.toEpochMilli() - startedAt.toEpochMilli();
    }
}
