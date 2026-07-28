package com.smart.tutor.operations.metrics;

import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;

@Component
public class ServiceMetricsCollector {

    private final MeterRegistry meterRegistry;

    public ServiceMetricsCollector(MeterRegistry meterRegistry) {
        this.meterRegistry = meterRegistry;
    }

    public void recordServiceCall(String serviceName, long durationMs, boolean success) {
        Timer.builder("operations.service.calls")
                .tag("service", serviceName)
                .tag("outcome", success ? "success" : "failure")
                .register(meterRegistry)
                .record(durationMs, TimeUnit.MILLISECONDS);
    }
}
