package com.smart.tutor.operations.metrics;

import org.springframework.stereotype.Component;

@Component
public class DatabaseMetricsPlaceholder {

    public DatabaseMetricsSnapshot collect() {
        return new DatabaseMetricsSnapshot(-1, -1, -1);
    }
}
