package com.smart.tutor.workflow.scheduler;

import org.springframework.scheduling.TaskScheduler;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.Instant;
import java.util.concurrent.ScheduledFuture;

@Component
public class FixedRateScheduler {

    private final TaskScheduler taskScheduler;

    public FixedRateScheduler(TaskScheduler taskScheduler) {
        this.taskScheduler = taskScheduler;
    }

    public ScheduledFuture<?> schedule(Runnable task, Duration period) {
        return taskScheduler.scheduleAtFixedRate(task, Instant.now().plus(period), period);
    }
}
