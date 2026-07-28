package com.smart.tutor.operations.metrics;

import io.micrometer.core.instrument.MeterRegistry;
import org.springframework.stereotype.Component;

@Component
public class MetricRegistryService {

    private final MeterRegistry meterRegistry;

    public MetricRegistryService(MeterRegistry meterRegistry) {
        this.meterRegistry = meterRegistry;
    }

    public void increment(String name, String... tags) {
        meterRegistry.counter(name, tags).increment();
    }

    public MeterRegistry underlyingRegistry() {
        return meterRegistry;
    }
}
