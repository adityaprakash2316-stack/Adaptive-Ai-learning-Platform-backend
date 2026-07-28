package com.smart.tutor.workflow.scheduler;

import com.smart.tutor.workflow.events.WorkflowEventPublisher;
import com.smart.tutor.workflow.metadata.ScheduleMetadata;
import com.smart.tutor.workflow.registry.ScheduleRegistry;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ScheduledFuture;

@Component
public class SchedulerManager {

    private final DynamicScheduler dynamicScheduler;
    private final ScheduleRegistry scheduleRegistry;
    private final WorkflowEventPublisher workflowEventPublisher;
    private final Map<String, ScheduledFuture<?>> activeSchedules = new ConcurrentHashMap<>();

    public SchedulerManager(DynamicScheduler dynamicScheduler, ScheduleRegistry scheduleRegistry, WorkflowEventPublisher workflowEventPublisher) {
        this.dynamicScheduler = dynamicScheduler;
        this.scheduleRegistry = scheduleRegistry;
        this.workflowEventPublisher = workflowEventPublisher;
    }

    public String scheduleTask(String scheduleName, String scheduleType, String expression, Runnable task) {
        String scheduleId = java.util.UUID.randomUUID().toString();
        ScheduleMetadata scheduleMetadata = new ScheduleMetadata(scheduleId, scheduleName, scheduleType, expression);
        ScheduledFuture<?> scheduledFuture = dynamicScheduler.schedule(task, scheduleMetadata);
        activeSchedules.put(scheduleId, scheduledFuture);
        scheduleRegistry.register(scheduleMetadata);
        workflowEventPublisher.publishSchedulerEvent(this, scheduleId, "SCHEDULED");
        return scheduleId;
    }

    public boolean cancel(String scheduleId) {
        ScheduledFuture<?> scheduledFuture = activeSchedules.remove(scheduleId);
        scheduleRegistry.deregister(scheduleId);
        if (scheduledFuture != null) {
            workflowEventPublisher.publishSchedulerEvent(this, scheduleId, "CANCELLED");
            return scheduledFuture.cancel(false);
        }
        return false;
    }
}
