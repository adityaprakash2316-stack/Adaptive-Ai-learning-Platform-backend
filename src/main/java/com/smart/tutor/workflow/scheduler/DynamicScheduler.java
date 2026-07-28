package com.smart.tutor.workflow.scheduler;

import com.smart.tutor.workflow.exception.SchedulerException;
import com.smart.tutor.workflow.metadata.ScheduleMetadata;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.concurrent.ScheduledFuture;

@Component
public class DynamicScheduler {

    private final CronScheduler cronScheduler;
    private final FixedDelayScheduler fixedDelayScheduler;
    private final FixedRateScheduler fixedRateScheduler;

    public DynamicScheduler(CronScheduler cronScheduler, FixedDelayScheduler fixedDelayScheduler, FixedRateScheduler fixedRateScheduler) {
        this.cronScheduler = cronScheduler;
        this.fixedDelayScheduler = fixedDelayScheduler;
        this.fixedRateScheduler = fixedRateScheduler;
    }

    public ScheduledFuture<?> schedule(Runnable task, ScheduleMetadata scheduleMetadata) {
        return switch (scheduleMetadata.scheduleType()) {
            case "CRON" -> cronScheduler.schedule(task, scheduleMetadata.expression());
            case "FIXED_DELAY" -> fixedDelayScheduler.schedule(task, Duration.ofMillis(Long.parseLong(scheduleMetadata.expression())));
            case "FIXED_RATE" -> fixedRateScheduler.schedule(task, Duration.ofMillis(Long.parseLong(scheduleMetadata.expression())));
            default -> throw new SchedulerException("Unsupported schedule type: " + scheduleMetadata.scheduleType());
        };
    }
}
