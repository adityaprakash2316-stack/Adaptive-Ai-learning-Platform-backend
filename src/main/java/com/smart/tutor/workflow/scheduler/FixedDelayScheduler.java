package com.smart.tutor.workflow.scheduler;

import org.springframework.scheduling.TaskScheduler;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.Instant;
import java.util.concurrent.ScheduledFuture;

@Component
public class FixedDelayScheduler {

    private final TaskScheduler taskScheduler;

    public FixedDelayScheduler(TaskScheduler taskScheduler) {
        this.taskScheduler = taskScheduler;
    }

    public ScheduledFuture<?> schedule(Runnable task, Duration delay) {
        return taskScheduler.scheduleWithFixedDelay(task, Instant.now().plus(delay), delay);
    }
}
