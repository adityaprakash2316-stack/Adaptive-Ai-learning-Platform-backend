package com.smart.tutor.operations.performance;

import com.smart.tutor.operations.configuration.PerformanceProperties;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.List;
import java.util.concurrent.ConcurrentLinkedDeque;
import java.util.stream.Collectors;

@Component
public class PerformanceCollector {

    private final ConcurrentLinkedDeque<PerformanceSample> samples = new ConcurrentLinkedDeque<>();
    private final PerformanceProperties performanceProperties;

    public PerformanceCollector(PerformanceProperties performanceProperties) {
        this.performanceProperties = performanceProperties;
    }

    public void record(String category, String operation, long durationMs, boolean success) {
        samples.addFirst(new PerformanceSample(category, operation, durationMs, success, Instant.now()));
        while (samples.size() > 2000) {
            samples.removeLast();
        }
    }

    public List<PerformanceSample> recent(String category) {
        return samples.stream()
                .filter(sample -> category == null || category.equals(sample.category()))
                .collect(Collectors.toList());
    }

    public boolean isSlow(long durationMs) {
        return durationMs >= performanceProperties.getSlowExecutionThresholdMs();
    }
}
