package com.smart.tutor.integration.monitoring;

import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;

@Component
public class EndpointMetricsService {

    private final MeterRegistry meterRegistry;

    public EndpointMetricsService(MeterRegistry meterRegistry) {
        this.meterRegistry = meterRegistry;
    }

    public void recordCall(String endpoint, long durationMs, boolean success) {
        Timer.builder("integration.gateway.endpoint.calls")
                .tag("endpoint", endpoint)
                .tag("outcome", success ? "success" : "failure")
                .register(meterRegistry)
                .record(durationMs, TimeUnit.MILLISECONDS);
    }
}
