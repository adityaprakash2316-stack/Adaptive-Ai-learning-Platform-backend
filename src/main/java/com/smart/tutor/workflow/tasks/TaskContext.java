package com.smart.tutor.workflow.tasks;

import java.util.Map;

public record TaskContext(
        String taskId,
        String correlationId,
        Map<String, Object> attributes) {

    public TaskContext {
        attributes = attributes == null ? Map.of() : Map.copyOf(attributes);
    }
}
