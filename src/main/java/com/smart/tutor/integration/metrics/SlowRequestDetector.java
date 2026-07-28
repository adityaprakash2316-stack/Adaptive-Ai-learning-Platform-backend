package com.smart.tutor.integration.metrics;

import com.smart.tutor.integration.logging.StructuredLogger;
import com.smart.tutor.integration.properties.MonitoringProperties;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class SlowRequestDetector {

    private final MonitoringProperties monitoringProperties;
    private final StructuredLogger structuredLogger;

    public SlowRequestDetector(MonitoringProperties monitoringProperties, StructuredLogger structuredLogger) {
        this.monitoringProperties = monitoringProperties;
        this.structuredLogger = structuredLogger;
    }

    public void inspect(String operation, long durationMs) {
        if (durationMs >= monitoringProperties.getSlowRequestThresholdMs()) {
            structuredLogger.warn("integration.slow_request", Map.of(
                    "operation", operation,
                    "durationMs", durationMs,
                    "thresholdMs", monitoringProperties.getSlowRequestThresholdMs()));
        }
    }
}
