package com.smart.tutor.workflow.cleanup;

import com.smart.tutor.operations.maintenance.MaintenanceTask;
import org.springframework.stereotype.Component;

@Component
public class CacheCleanupPlaceholderTask implements MaintenanceTask {

    @Override
    public String name() {
        return "cache-cleanup-placeholder";
    }

    @Override
    public void execute() {
    }
}
