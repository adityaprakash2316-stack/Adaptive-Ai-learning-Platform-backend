package com.smart.tutor.workflow.tasks;

import com.smart.tutor.workflow.metadata.TaskMetadata;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class TaskFactory {

    public TaskContext newContext(String correlationId) {
        return new TaskContext(UUID.randomUUID().toString(), correlationId, java.util.Map.of());
    }

    public TaskMetadata newMetadata(String taskName) {
        return TaskMetadata.of(taskName);
    }
}
