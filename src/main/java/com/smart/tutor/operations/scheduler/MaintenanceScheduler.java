package com.smart.tutor.operations.scheduler;

import com.smart.tutor.operations.maintenance.MaintenanceTask;
import com.smart.tutor.operations.monitoring.BackgroundTaskMonitor;
import com.smart.tutor.operations.monitoring.BackgroundTaskStatus;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.List;

@Component
public class MaintenanceScheduler {

    private final List<MaintenanceTask> maintenanceTasks;
    private final BackgroundTaskMonitor backgroundTaskMonitor;

    public MaintenanceScheduler(List<MaintenanceTask> maintenanceTasks, BackgroundTaskMonitor backgroundTaskMonitor) {
        this.maintenanceTasks = maintenanceTasks;
        this.backgroundTaskMonitor = backgroundTaskMonitor;
    }

    @Scheduled(fixedDelayString = "${operations.monitoring.refresh-interval-ms:30000}")
    public void runMaintenanceTasks() {
        for (MaintenanceTask task : maintenanceTasks) {
            long startedAt = System.nanoTime();
            boolean success = true;
            try {
                task.execute();
            } catch (Exception exception) {
                success = false;
            } finally {
                long durationMs = (System.nanoTime() - startedAt) / 1_000_000;
                backgroundTaskMonitor.recordRun(new BackgroundTaskStatus(task.name(), Instant.now(), success, durationMs));
            }
        }
    }
}
