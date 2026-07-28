package com.smart.tutor.workflow.events;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;

@Component
public class WorkflowEventPublisher {

    private final ApplicationEventPublisher applicationEventPublisher;

    public WorkflowEventPublisher(ApplicationEventPublisher applicationEventPublisher) {
        this.applicationEventPublisher = applicationEventPublisher;
    }

    public void publishTaskEvent(Object source, String taskId, String status) {
        applicationEventPublisher.publishEvent(new TaskEvent(source, taskId, status));
    }

    public void publishSchedulerEvent(Object source, String scheduleId, String action) {
        applicationEventPublisher.publishEvent(new SchedulerEvent(source, scheduleId, action));
    }

    public void publishBatchEvent(Object source, String batchId, String status) {
        applicationEventPublisher.publishEvent(new BatchEvent(source, batchId, status));
    }

    public void publishExecutionEvent(Object source, String workflowId, boolean success, long durationMs) {
        applicationEventPublisher.publishEvent(new WorkflowExecutionEvent(source, workflowId, success, durationMs));
    }

    public void publishLifecycleEvent(Object source, String subjectId, com.smart.tutor.workflow.lifecycle.JobLifecycleState state) {
        applicationEventPublisher.publishEvent(new WorkflowLifecycleEvent(source, subjectId, state));
    }
}
