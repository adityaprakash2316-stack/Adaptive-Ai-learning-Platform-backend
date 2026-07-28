package com.smart.tutor.integration.monitoring;

import io.micrometer.core.instrument.Meter;
import io.micrometer.core.instrument.MeterRegistry;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;

@Component
public class ApplicationMetricsService {

    private final MeterRegistry meterRegistry;

    public ApplicationMetricsService(MeterRegistry meterRegistry) {
        this.meterRegistry = meterRegistry;
    }

    public ApplicationMetricsSnapshot snapshot() {
        Map<String, Double> counters = new LinkedHashMap<>();
        for (Meter meter : meterRegistry.getMeters()) {
            String name = meter.getId().getName();
            if (name.startsWith("integration.")) {
                meter.measure().forEach(measurement ->
                        counters.put(name + "." + measurement.getStatistic().name(), measurement.getValue()));
            }
        }
        return new ApplicationMetricsSnapshot(counters, Instant.now());
    }
}
