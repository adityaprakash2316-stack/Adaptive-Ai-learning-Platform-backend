package com.smart.tutor.operations.diagnostics;

import java.time.Instant;
import java.util.List;
import java.util.Map;

public record DiagnosticSnapshot(
        List<String> deadlockedThreads,
        Map<String, String> systemProperties,
        Instant capturedAt) {
}
