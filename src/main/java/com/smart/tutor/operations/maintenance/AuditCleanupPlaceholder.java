package com.smart.tutor.operations.maintenance;

import org.springframework.stereotype.Component;

@Component
public class AuditCleanupPlaceholder implements MaintenanceTask {

    @Override
    public String name() {
        return "audit-cleanup-placeholder";
    }

    @Override
    public void execute() {
    }
}
