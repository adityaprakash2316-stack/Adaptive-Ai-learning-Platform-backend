package com.smart.tutor.operations.performance;

import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Component
public class PerformanceReportService {

    private final PerformanceCollector performanceCollector;

    public PerformanceReportService(PerformanceCollector performanceCollector) {
        this.performanceCollector = performanceCollector;
    }

    public PerformanceReport buildReport() {
        List<PerformanceSample> all = performanceCollector.recent(null);
        Map<String, List<PerformanceSample>> byCategory = all.stream()
                .collect(Collectors.groupingBy(PerformanceSample::category));
        Map<String, Double> averages = new LinkedHashMap<>();
        byCategory.forEach((category, samples) -> averages.put(category,
                samples.stream().mapToLong(PerformanceSample::durationMs).average().orElse(0.0)));
        long slowCount = all.stream().filter(sample -> performanceCollector.isSlow(sample.durationMs())).count();
        return new PerformanceReport(averages, slowCount, all.size(), Instant.now());
    }
}
