package com.smart.tutor.workflow.maintenance;

import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.Map;

@Component
public class MaintenanceManager {

    private final CleanupManager cleanupManager;

    public MaintenanceManager(CleanupManager cleanupManager) {
        this.cleanupManager = cleanupManager;
    }

    public Map<String, Instant> runMaintenanceNow() {
        return cleanupManager.runAllCleanupTasks();
    }
}
