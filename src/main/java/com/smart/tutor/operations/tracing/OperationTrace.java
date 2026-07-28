package com.smart.tutor.operations.tracing;

import java.util.List;

public record OperationTrace(
        String traceId,
        String operationName,
        List<ExecutionTrace> executions) {

    public OperationTrace {
        executions = executions == null ? List.of() : List.copyOf(executions);
    }
}
