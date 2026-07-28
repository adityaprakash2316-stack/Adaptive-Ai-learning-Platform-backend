package com.smart.tutor.workflow.executor;

import com.smart.tutor.workflow.processor.TaskProcessor;
import com.smart.tutor.workflow.tasks.Task;
import com.smart.tutor.workflow.tasks.TaskContext;
import com.smart.tutor.workflow.tasks.TaskResult;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

import java.util.concurrent.CompletableFuture;

@Component
public class TaskExecutorService {

    private final TaskProcessor taskProcessor;

    public TaskExecutorService(TaskProcessor taskProcessor) {
        this.taskProcessor = taskProcessor;
    }

    public <INPUT, OUTPUT> TaskResult executeSync(Task<INPUT, OUTPUT> task, INPUT input, TaskContext taskContext) {
        return taskProcessor.process(task, input, taskContext);
    }

    @Async("workflowTaskExecutor")
    public <INPUT, OUTPUT> CompletableFuture<TaskResult> executeAsync(Task<INPUT, OUTPUT> task, INPUT input, TaskContext taskContext) {
        return CompletableFuture.completedFuture(taskProcessor.process(task, input, taskContext));
    }
}
