package com.smart.tutor.operations.metrics;

import io.micrometer.core.instrument.MeterRegistry;
import org.springframework.stereotype.Component;

@Component
public class ApplicationMetricsCollector {

    private final MeterRegistry meterRegistry;

    public ApplicationMetricsCollector(MeterRegistry meterRegistry) {
        this.meterRegistry = meterRegistry;
    }

    public void recordApplicationEvent(String eventName) {
        meterRegistry.counter("operations.application.events", "event", eventName).increment();
    }

    public double eventCount(String eventName) {
        var counter = meterRegistry.find("operations.application.events").tag("event", eventName).counter();
        return counter == null ? 0.0 : counter.count();
    }
}
