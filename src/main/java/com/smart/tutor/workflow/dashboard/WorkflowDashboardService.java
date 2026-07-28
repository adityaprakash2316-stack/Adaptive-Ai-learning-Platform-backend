package com.smart.tutor.workflow.dashboard;

import com.smart.tutor.workflow.metadata.WorkflowMetadata;
import com.smart.tutor.workflow.queue.BackgroundQueue;
import com.smart.tutor.workflow.queue.BackgroundQueueStatus;
import com.smart.tutor.workflow.registry.TaskRegistry;
import com.smart.tutor.workflow.registry.WorkflowRegistry;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.List;
import java.util.Map;

@Component
public class WorkflowDashboardService {

    private final WorkflowRegistry workflowRegistry;
    private final TaskRegistry taskRegistry;
    private final BackgroundQueue backgroundQueue;

    public WorkflowDashboardService(WorkflowRegistry workflowRegistry, TaskRegistry taskRegistry, BackgroundQueue backgroundQueue) {
        this.workflowRegistry = workflowRegistry;
        this.taskRegistry = taskRegistry;
        this.backgroundQueue = backgroundQueue;
    }

    public WorkflowDashboardResponse buildWorkflowDashboard() {
        List<WorkflowMetadata> workflows = workflowRegistry.findAll();
        WorkflowExecutionSummary summary = new WorkflowExecutionSummary(workflows.size(), workflows.size(), 0);
        return new WorkflowDashboardResponse(workflows, summary, Instant.now());
    }

    public TaskDashboardResponse buildTaskDashboard() {
        return new TaskDashboardResponse(taskRegistry.allTasks().keySet(), Instant.now());
    }

    public JobDashboardResponse buildJobDashboard() {
        return new JobDashboardResponse(new BackgroundQueueStatus(backgroundQueue.size()), Map.of(), Instant.now());
    }
}
