package com.smart.tutor.operations.performance;

import com.smart.tutor.operations.logging.CentralLoggingService;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class SlowExecutionDetector {

    private final PerformanceCollector performanceCollector;
    private final CentralLoggingService centralLoggingService;

    public SlowExecutionDetector(PerformanceCollector performanceCollector, CentralLoggingService centralLoggingService) {
        this.performanceCollector = performanceCollector;
        this.centralLoggingService = centralLoggingService;
    }

    public void inspect(String category, String operation, long durationMs) {
        if (performanceCollector.isSlow(durationMs)) {
            centralLoggingService.logWarn("performance.slow_execution", Map.of(
                    "category", category,
                    "operation", operation,
                    "durationMs", durationMs));
        }
    }
}
