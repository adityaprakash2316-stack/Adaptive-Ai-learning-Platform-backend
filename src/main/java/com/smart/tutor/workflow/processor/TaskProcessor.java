package com.smart.tutor.workflow.processor;

import com.smart.tutor.workflow.tasks.Task;
import com.smart.tutor.workflow.tasks.TaskContext;
import com.smart.tutor.workflow.tasks.TaskResult;
import org.springframework.stereotype.Component;

@Component
public class TaskProcessor {

    public <INPUT, OUTPUT> TaskResult process(Task<INPUT, OUTPUT> task, INPUT input, TaskContext taskContext) {
        try {
            OUTPUT output = task.run(input, taskContext);
            return TaskResult.success(taskContext.taskId(), output);
        } catch (Exception exception) {
            return TaskResult.failure(taskContext.taskId(), String.valueOf(exception.getMessage()));
        }
    }
}
