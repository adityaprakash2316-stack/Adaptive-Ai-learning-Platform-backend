package com.smart.tutor.workflow.maintenance;

import com.smart.tutor.workflow.cleanup.CacheCleanupPlaceholderTask;
import com.smart.tutor.workflow.cleanup.ExpiredSessionCleanupPlaceholderTask;
import com.smart.tutor.workflow.cleanup.OldLogCleanupPlaceholderTask;
import com.smart.tutor.workflow.cleanup.TemporaryFileCleanupTask;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;

@Component
public class CleanupManager {

    private final TemporaryFileCleanupTask temporaryFileCleanupTask;
    private final CacheCleanupPlaceholderTask cacheCleanupPlaceholderTask;
    private final OldLogCleanupPlaceholderTask oldLogCleanupPlaceholderTask;
    private final ExpiredSessionCleanupPlaceholderTask expiredSessionCleanupPlaceholderTask;

    public CleanupManager(TemporaryFileCleanupTask temporaryFileCleanupTask,
                           CacheCleanupPlaceholderTask cacheCleanupPlaceholderTask,
                           OldLogCleanupPlaceholderTask oldLogCleanupPlaceholderTask,
                           ExpiredSessionCleanupPlaceholderTask expiredSessionCleanupPlaceholderTask) {
        this.temporaryFileCleanupTask = temporaryFileCleanupTask;
        this.cacheCleanupPlaceholderTask = cacheCleanupPlaceholderTask;
        this.oldLogCleanupPlaceholderTask = oldLogCleanupPlaceholderTask;
        this.expiredSessionCleanupPlaceholderTask = expiredSessionCleanupPlaceholderTask;
    }

    public Map<String, Instant> runAllCleanupTasks() {
        Map<String, Instant> results = new LinkedHashMap<>();
        temporaryFileCleanupTask.execute();
        results.put(temporaryFileCleanupTask.name(), Instant.now());
        cacheCleanupPlaceholderTask.execute();
        results.put(cacheCleanupPlaceholderTask.name(), Instant.now());
        oldLogCleanupPlaceholderTask.execute();
        results.put(oldLogCleanupPlaceholderTask.name(), Instant.now());
        expiredSessionCleanupPlaceholderTask.execute();
        results.put(expiredSessionCleanupPlaceholderTask.name(), Instant.now());
        return results;
    }
}
