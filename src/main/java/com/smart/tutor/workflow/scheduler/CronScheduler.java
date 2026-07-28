package com.smart.tutor.workflow.scheduler;

import org.springframework.scheduling.TaskScheduler;
import org.springframework.scheduling.support.CronTrigger;
import org.springframework.stereotype.Component;

import java.util.concurrent.ScheduledFuture;

@Component
public class CronScheduler {

    private final TaskScheduler taskScheduler;

    public CronScheduler(TaskScheduler taskScheduler) {
        this.taskScheduler = taskScheduler;
    }

    public ScheduledFuture<?> schedule(Runnable task, String cronExpression) {
        return taskScheduler.schedule(task, new CronTrigger(cronExpression));
    }
}
