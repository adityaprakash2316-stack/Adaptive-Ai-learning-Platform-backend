package com.smart.tutor.operations.maintenance;

import com.smart.tutor.operations.performance.PerformanceCollector;
import org.springframework.stereotype.Component;

@Component
public class CleanupTask implements MaintenanceTask {

    private final PerformanceCollector performanceCollector;

    public CleanupTask(PerformanceCollector performanceCollector) {
        this.performanceCollector = performanceCollector;
    }

    @Override
    public String name() {
        return "cleanup-task";
    }

    @Override
    public void execute() {
        performanceCollector.recent(null);
    }
}
