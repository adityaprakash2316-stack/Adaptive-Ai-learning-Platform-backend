package com.smart.tutor.workflow.cleanup;

import com.smart.tutor.operations.maintenance.MaintenanceTask;
import org.springframework.stereotype.Component;

@Component
public class ExpiredSessionCleanupPlaceholderTask implements MaintenanceTask {

    @Override
    public String name() {
        return "expired-session-cleanup-placeholder";
    }

    @Override
    public void execute() {
    }
}
