package com.smart.tutor.operations.monitoring;

import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class BackgroundTaskMonitor {

    private final Map<String, BackgroundTaskStatus> taskStatuses = new ConcurrentHashMap<>();

    public void recordRun(BackgroundTaskStatus backgroundTaskStatus) {
        taskStatuses.put(backgroundTaskStatus.taskName(), backgroundTaskStatus);
    }

    public Map<String, BackgroundTaskStatus> allTasks() {
        return Map.copyOf(taskStatuses);
    }
}
