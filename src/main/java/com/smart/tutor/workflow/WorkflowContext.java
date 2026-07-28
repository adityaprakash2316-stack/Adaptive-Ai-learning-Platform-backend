package com.smart.tutor.workflow;

import java.util.Map;

public record WorkflowContext(
        String workflowId,
        String correlationId,
        Map<String, Object> variables) {

    public WorkflowContext {
        variables = variables == null ? Map.of() : Map.copyOf(variables);
    }
}
