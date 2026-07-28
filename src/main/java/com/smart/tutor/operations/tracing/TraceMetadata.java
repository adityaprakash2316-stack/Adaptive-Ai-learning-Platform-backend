package com.smart.tutor.operations.tracing;

import java.time.Instant;
import java.util.Map;

public record TraceMetadata(
        String traceId,
        Instant startedAt,
        Map<String, String> tags) {

    public TraceMetadata {
        tags = tags == null ? Map.of() : Map.copyOf(tags);
    }
}
