package com.smart.tutor.workflow.cleanup;

import com.smart.tutor.operations.maintenance.MaintenanceTask;
import com.smart.tutor.workflow.configuration.MaintenanceProperties;
import org.springframework.stereotype.Component;

import java.io.File;
import java.util.Objects;

@Component
public class TemporaryFileCleanupTask implements MaintenanceTask {

    private static final String MANAGED_PREFIX = "smart-tutor-workflow-";

    private final MaintenanceProperties maintenanceProperties;

    public TemporaryFileCleanupTask(MaintenanceProperties maintenanceProperties) {
        this.maintenanceProperties = maintenanceProperties;
    }

    @Override
    public String name() {
        return "temporary-file-cleanup";
    }

    @Override
    public void execute() {
        if (!maintenanceProperties.isEnabled()) {
            return;
        }
        File directory = new File(maintenanceProperties.getTemporaryFileDirectory());
        File[] files = directory.listFiles((dir, name) -> name.startsWith(MANAGED_PREFIX));
        if (files == null) {
            return;
        }
        long cutoff = System.currentTimeMillis() - maintenanceProperties.getTemporaryFileMaxAgeMs();
        for (File file : files) {
            if (Objects.requireNonNull(file).isFile() && file.lastModified() < cutoff) {
                file.delete();
            }
        }
    }
}
