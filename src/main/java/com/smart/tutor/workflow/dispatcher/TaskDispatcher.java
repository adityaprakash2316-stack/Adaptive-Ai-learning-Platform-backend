package com.smart.tutor.workflow.dispatcher;

import com.smart.tutor.workflow.events.WorkflowEventPublisher;
import com.smart.tutor.workflow.executor.TaskExecutorService;
import com.smart.tutor.workflow.tasks.Task;
import com.smart.tutor.workflow.tasks.TaskContext;
import com.smart.tutor.workflow.tasks.TaskResult;
import org.springframework.stereotype.Component;

@Component
public class TaskDispatcher {

    private final TaskExecutorService taskExecutorService;
    private final WorkflowEventPublisher workflowEventPublisher;

    public TaskDispatcher(TaskExecutorService taskExecutorService, WorkflowEventPublisher workflowEventPublisher) {
        this.taskExecutorService = taskExecutorService;
        this.workflowEventPublisher = workflowEventPublisher;
    }

    public <INPUT, OUTPUT> TaskResult dispatch(Task<INPUT, OUTPUT> task, INPUT input, TaskContext taskContext) {
        workflowEventPublisher.publishTaskEvent(this, taskContext.taskId(), "DISPATCHED");
        TaskResult taskResult = taskExecutorService.executeSync(task, input, taskContext);
        workflowEventPublisher.publishTaskEvent(this, taskContext.taskId(), taskResult.success() ? "SUCCEEDED" : "FAILED");
        return taskResult;
    }
}
