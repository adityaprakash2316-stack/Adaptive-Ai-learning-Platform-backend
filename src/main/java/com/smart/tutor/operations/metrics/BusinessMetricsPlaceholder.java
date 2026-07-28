package com.smart.tutor.operations.metrics;

import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class BusinessMetricsPlaceholder {

    public Map<String, Double> collect() {
        return Map.of();
    }
}
