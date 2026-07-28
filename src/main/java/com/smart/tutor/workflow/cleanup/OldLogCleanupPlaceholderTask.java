package com.smart.tutor.workflow.cleanup;

import com.smart.tutor.operations.maintenance.MaintenanceTask;
import org.springframework.stereotype.Component;

@Component
public class OldLogCleanupPlaceholderTask implements MaintenanceTask {

    @Override
    public String name() {
        return "old-log-cleanup-placeholder";
    }

    @Override
    public void execute() {
    }
}
