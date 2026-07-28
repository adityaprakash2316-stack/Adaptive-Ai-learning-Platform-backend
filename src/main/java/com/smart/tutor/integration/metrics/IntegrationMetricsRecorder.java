package com.smart.tutor.integration.metrics;

import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;

@Component
public class IntegrationMetricsRecorder {

    private final MeterRegistry meterRegistry;

    public IntegrationMetricsRecorder(MeterRegistry meterRegistry) {
        this.meterRegistry = meterRegistry;
    }

    public void recordCall(String serviceId, String operation, long durationMs, boolean success) {
        Timer.builder("integration.client.calls")
                .tag("service", serviceId)
                .tag("operation", operation)
                .tag("outcome", success ? "success" : "failure")
                .register(meterRegistry)
                .record(durationMs, TimeUnit.MILLISECONDS);
        meterRegistry.counter("integration.client.calls.count",
                        "service", serviceId, "operation", operation, "outcome", success ? "success" : "failure")
                .increment();
    }

    public void recordFallback(String serviceId, String operation) {
        meterRegistry.counter("integration.client.fallbacks", "service", serviceId, "operation", operation)
                .increment();
    }
}
