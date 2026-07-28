package com.smart.tutor.operations.metrics;

import org.springframework.stereotype.Component;

@Component
public class LlmMetricsPlaceholder {

    public LlmMetricsSnapshot collect() {
        return new LlmMetricsSnapshot(-1, -1, -1);
    }
}
