package com.smart.tutor.operations.metrics;

import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;

@Component
public class EndpointMetricsCollector {

    private final MeterRegistry meterRegistry;

    public EndpointMetricsCollector(MeterRegistry meterRegistry) {
        this.meterRegistry = meterRegistry;
    }

    public void recordEndpointCall(String endpoint, long durationMs, int statusCode) {
        Timer.builder("operations.endpoint.calls")
                .tag("endpoint", endpoint)
                .tag("status", String.valueOf(statusCode))
                .register(meterRegistry)
                .record(durationMs, TimeUnit.MILLISECONDS);
    }
}
