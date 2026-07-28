package com.smart.tutor.operations.diagnostics;

import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;

@Component
public class DiagnosticService {

    private static final String[] EXPOSED_PROPERTY_KEYS = {
            "java.version", "java.vendor", "os.name", "os.arch"
    };

    private final DeadlockDetector deadlockDetector;

    public DiagnosticService(DeadlockDetector deadlockDetector) {
        this.deadlockDetector = deadlockDetector;
    }

    public DiagnosticSnapshot captureSnapshot() {
        Map<String, String> properties = new LinkedHashMap<>();
        for (String key : EXPOSED_PROPERTY_KEYS) {
            properties.put(key, System.getProperty(key));
        }
        return new DiagnosticSnapshot(deadlockDetector.detect(), properties, Instant.now());
    }
}
